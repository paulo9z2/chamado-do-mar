# Animações — Parte 00: Auditoria e arquitetura

> Estado: AUDITORIA CONCLUÍDA — arquitetura recomendada definida; liberar Parte 01 após validação do protótipo de renderização. Nenhuma alteração de gameplay foi feita nesta etapa.

## 1. Ambiente confirmado

- Minecraft 26.3, Fabric Loader 0.19.5, Fabric API 0.161.0+26.3, Java 25.
- O perfil Modrinth contém `geckolib-fabric-26.3-5.5.7.jar` (SHA-256 `0E397991DAE6E1AEE9A342F80B740FE4FEF6D161DC8ABE694C6A555317163F82`).
- O JAR GeckoLib declara suporte a Minecraft >=26.3, Fabric API >=0.160.5+26.3 e Java >=25; portanto a versão instalada corresponde ao ambiente do projeto.
- `build.gradle` ainda não declara GeckoLib e `fabric.mod.json` não o declara em `depends` ou `recommends`. O mod atualmente compila sem importar GeckoLib.
- GeckoLib 5.5.7 inclui APIs `GeoAnimatable`, `GeoEntityRenderer` e `GeoReplacedEntityRenderer`; a documentação 5.5 descreve animação de entidades, enquanto a documentação de substituição de entidades consultada é marcada 5.6+. Não assumir que exemplos 5.6 funcionam literalmente em 5.5.7.

## 2. Estado atual auditado

### Jogador

- `TridentFlightManager.tryStartFlight` cria a sessão no servidor somente se G estiver marcada como pressionada, o tridente pertencer ao jogador e as condições de voo forem válidas.
- `FlightKeyPayload` envia apenas mudanças de estado pressionada/solta; o servidor mantém `FLIGHT_KEY_HELD` e `ACTIVE_FLIGHTS`.
- `endFlight` encerra sessão e limpa a flag vanilla de auto-spin. O cliente local também envia `false` quando a tecla é solta ou a GUI abre.
- `AvatarRendererMixin` atualmente chama `updateTridentFlight(entity.isAutoSpinAttack(), ...)`. Isso é amplo demais: auto-spin também pode ser acionado por Riptide vanilla e não é prova de que há uma sessão Loyalty ativa. Risco confirmado de misturar duas animações.
- `HumanoidModelFlightAnimationMixin` modifica diretamente as partes do `HumanoidModel` no fim de `setupAnim`. É procedural, não uma timeline de keyframes; não há estados de entrada, cruzeiro, desaceleração e saída separados. O blend é calculado a partir do render state.
- `AvatarRenderStateMixin` guarda o estado apenas no objeto de renderização local; isso é bom para apresentação, mas a origem do booleano precisa ser uma flag sincronizada e inequívoca do estado Loyalty, não `isAutoSpinAttack` genérico.
- A animação deve continuar sem substituir `AvatarRenderer` inteiro: preservar skin padrão/slim, camadas de armadura, capa, elytra, itens nas mãos, invisibilidade e nameplate.

### Tridente

- `LoyalTridentRenderer` substitui o renderer da entidade vanilla TRIDENT e seleciona modelos existentes (Loyal, Mjolnir, Stormbreaker, Percy e vanilla).
- O renderer aplica rotação contínua baseada em `ageInTicks`; a velocidade varia com `charge`. Não existem clipes separados para lançamento, cruzeiro, impacto, retorno ou captura.
- `ThrownTridentMixin` mantém `MANUAL_WAITING` em `SynchedEntityData`, persistido em save data. Isso distingue esperando/parado de retorno em parte da lógica.
- `manualLoyalty$recall()` define `MANUAL_WAITING=false` e `dealtDamage=true`; a lógica vanilla de `ThrownTrident#tick` prossegue com o comportamento de retorno Loyalty. O estado sincronizado é um bom sinal inicial para distinguir ida/espera/retorno, mas precisa ser cruzado com posição, velocidade, `inGround`, `dealtDamage`, pickup e remoção.
- Recall interdimensional teleporta a entidade antes de iniciar recall. Deve ter apresentação de partida/chegada, não uma trilha física entre dimensões.
- `onHitBlock` é injetado em `AbstractArrowMixin` (método-base confirmado em 26.3); `onHitEntity` tem callbacks no `ThrownTridentMixin`. Não adicionar injeções redundantes em subclasses sem conferir a hierarquia real.

## 3. Contrato de estados proposto

### Estado do tridente (autoridade do servidor)

`HELD -> OUTBOUND -> IMPACTED/WAITING -> RETURNING -> CAUGHT`

Terminais/alternativos: `DROPPED`, `REMOVED`, `TELEPORTED_FOR_RECALL`, `OWNER_UNAVAILABLE`, `CANCELLED`.

- `HELD`: item está na mão; nenhuma entidade projetil.
- `OUTBOUND`: entidade criada e em deslocamento para longe do dono.
- `IMPACTED`: evento de colisão confirmado; pode transitar para `WAITING` ou retorno conforme a regra atual.
- `WAITING`: `MANUAL_WAITING=true`, parado/ancorado/sentinela aguardando. A apresentação pode ter idle sutil.
- `RETURNING`: recall iniciado de fato; `MANUAL_WAITING=false` e comportamento de retorno ativo. Validar com `dealtDamage`, `inGround`, owner e movimento.
- `CAUGHT`: pickup confirmado pelo servidor; sincronizar evento visual de captura com a remoção/transferência real do item.

### Estado da animação do jogador (apresentação client-side)

`NONE -> FLIGHT_ENTER -> FLIGHT_CRUISE -> FLIGHT_BRAKE -> FALL/LAND -> NONE`.

- A origem deve ser a sessão de voo Loyalty do jogador, não o sinal vanilla genérico de auto-spin.
- Servidor é autoridade para início/fim da sessão; cliente interpola poses e curvas entre eventos.
- A tecla G controla apenas a sessão de acompanhamento. Não deve ser necessária no cliente observador: o estado sincronizado é que reproduz a animação remota.
- Soltar G encerra a sessão no servidor no próximo processamento de payload, e a apresentação entra em saída imediatamente após receber o fim.
- Riptide vanilla tem estado/identificador visual separado e não pode disparar a pose Loyalty.

### Estado de arremesso

`IDLE -> WINDUP -> RELEASE -> FOLLOW_THROUGH -> IDLE`.

- Preparação acompanha o tempo real de carga do servidor.
- RELEASE deve coincidir com criação efetiva do projétil.
- Cancelamentos (troca de item, mão, morte, GUI, desconexão, tecla solta antes do mínimo) limpam o estado.

## 4. Arquitetura recomendada

### Jogador: manter o renderer vanilla e usar animação aditiva controlada

- Continuar usando mixins pontuais em `AvatarRenderer`/`HumanoidModel` somente para extrair estado e aplicar pose aditiva no modelo vanilla.
- Criar um estado visual próprio sincronizado, por exemplo flags/tipo de animação no `Avatar` ou payloads de evento com início/fim e tipo; evitar depender de `isAutoSpinAttack`.
- Não substituir o renderer completo do jogador por GeckoLib na primeira versão: isso aumenta risco de quebrar skin, slim arms, armadura, capa, elytra, itens e compatibilidade.
- Para animações de corpo do jogador, Blockbench pode servir como referência/rig e timeline; exportar keyframes não significa que o renderer vanilla irá executá-los. A reprodução precisa de um adaptador para `ModelPart` ou sistema próprio.

### Tridente: protótipo GeckoLib é candidato, não decisão final

- GeckoLib é adequado conceitualmente para keyframes, easing e animações de entidades; a versão do perfil é compatível com o Minecraft usado.
- Porém o projeto já tem um renderer customizado complexo com cinco variantes de modelo, brilho, foil e render-state customizado. Substituí-lo por `GeoReplacedEntityRenderer` pode perder essas características e os exemplos de substituição consultados são documentação 5.6+.
- Antes de migrar, fazer um spike em branch/área isolada com um modelo de teste e confirmar API 5.5.7, render-state, sincronização de controllers e coexistência com `LoyalTridentRenderer`.
- Alternativa segura: manter `LoyalTridentRenderer` e adicionar timelines procedurais/keyframes em `ModelPart` ou um controlador leve. Blockbench pode desenhar/planejar o rig; exportação Bedrock/GeckoLib exige pipeline de conversão/integração.

### Ferramentas

- **Blockbench**: recomendado para modelar/rigar o tridente, organizar bones e criar clipes visuais; melhor ferramenta para ativos Minecraft.
- **GeckoLib 5.5.7**: candidato para reproduzir keyframes no tridente depois do spike de compatibilidade.
- **Blender**: reservado para cinemática/estudo de movimento, referências de corpo humano ou renders; não é o caminho direto para animação do `HumanoidModel` vanilla.

## 5. Plano de implementação liberado para Parte 01

1. Corrigir a fonte do estado de voo: não usar `isAutoSpinAttack` como identidade Loyalty. Criar/usar estado sincronizado específico de voo Loyalty, com limpeza em todos os caminhos.
2. Fazer protótipo de pose de jogador com fases `ENTER`, `CRUISE`, `BRAKE/RELEASE`, primeiro em terceira pessoa e com fallback vanilla.
3. Validar que Riptide vanilla não ativa a pose customizada.
4. Integrar animação de wind-up/release no mesmo contrato de estados, sem alterar física/força do arremesso.
5. Só então avaliar primeira pessoa e assets de Blockbench.

## 6. Riscos e mitigação

| Risco | Mitigação |
|---|---|
| Riptide confundido com voo Loyalty | Estado de sessão específico sincronizado pelo servidor |
| Renderer de jogador incompatível | Manter AvatarRenderer/HumanoidModel vanilla; não substituir renderer |
| GeckoLib 5.5.7 difere de docs 5.6 | Prova de conceito isolada, compilar contra JAR exato |
| Estado preso após soltura/desconexão | Limpeza em release, death, disconnect, dimension change, entity removal e timeout |
| LAN com poses diferentes | Eventos autoritativos do servidor e interpolação local |
| Animação alterar gameplay | Render-only; nunca escrever velocidade, hitbox, dano ou pickup a partir do controller |
| Mudança quebrar variantes de tridente | Preservar renderer atual até validar paridade visual de todos os estilos |

## 7. Critérios de aprovação da Parte 00

- [x] Dependências e versões verificadas no projeto e no perfil.
- [x] Caminho de arremesso, sessão G, estado do projétil e callbacks de colisão/retorno mapeados.
- [x] Identificado o conflito entre `isAutoSpinAttack` e Riptide.
- [x] Arquitetura inicial definida sem substituir renderer do jogador.
- [x] Riscos e contrato de estados documentados.
- [ ] Protótipo da Parte 01 validado em singleplayer e LAN (critério de liberação para concluir Parte 01, não bloqueia a auditoria documental).

## Referências

- GeckoLib 5.5.7 Fabric 26.3: https://modrinth.com/mod/geckolib/version/5.5.7
- GeckoLib changelog/support: https://modrinth.com/mod/geckolib/changelog?l=fabric
- GeckoLib 5 entity renderer: https://wiki.geckolib.com/docs/geckolib5/entities/the-entity-renderer/
- GeckoLib replaced entity renderer (documentação 5.6+, usar apenas como referência futura): https://wiki.geckolib.com/docs/geckolib5_6/entities/replaced-entities/creating-the-renderer/

## Resultado

Parte 00 concluída como auditoria e arquitetura. Próxima tarefa: Parte 01 — protótipo de estado de voo específico + animação de preparação/arremesso. Não iniciar migração completa para GeckoLib até o spike demonstrar compatibilidade com 5.5.7.
