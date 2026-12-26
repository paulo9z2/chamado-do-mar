# Chamado do Mar — Plano de Animações

> Roadmap técnico em partes pequenas e verificáveis. Cada parte deve ser lida, implementada, compilada, testada e revisada antes de iniciar a seguinte. Não avançar automaticamente quando um critério falhar.

## Objetivo

Transformar as ações do tridente em uma sequência visual coesa: preparação, arremesso, voo de ida, impacto/espera, retorno, captura e ações especiais. A prioridade é animação visível e sincronizada para quem executa e para observadores em LAN, sem quebrar o renderer padrão, skins, armaduras, capas, itens, HUD ou as mecânicas existentes.

## Estado atual (baseline)

- Minecraft 26.3, Fabric, mod Chamado do Mar 3.5.0.
- O projeto tem GeckoLib instalado no perfil Modrinth (`geckolib-fabric-26.3-5.5.7`), mas o `build.gradle` e `fabric.mod.json` do mod ainda não declaram GeckoLib como dependência. Não assumir que pode ser importado no build até declarar e validar a dependência.
- Existe wind-up customizado para arremesso carregado e uma pose procedural de voo no `HumanoidModel` acionada pelo estado de auto-spin.
- A pose de voo atual não é uma animação completa: não existem sequências independentes de arremesso, voo do tridente, retorno ou captura. O usuário relatou que sentiu falta das animações; a pose existente deve ser auditada e substituída/refinada na etapa própria.
- O controle do voo do jogador usa a tecla G e é independente da animação do projétil. Soltar G deve continuar encerrando o acompanhamento sem alterar o movimento/retorno normal do tridente.
- Último JAR do perfil foi sincronizado com o build de 25/12/2026 (SHA-256 `5C991982D2814D34F8AE1333C7B2883FB472988552C1493AC3943A4BAA459C69`). Confirmar hash novamente ao atualizar.

## Princípios obrigatórios

1. **Não alterar gameplay por estética**: nenhuma animação pode mudar velocidade, dano, colisão, Loyalty, Channeling, Riptide, chunk tickets, inventário ou autoridade do servidor.
2. **Servidor decide estados**: eventos importantes (lançou, atingiu, começou retorno, foi capturado) devem ter origem autoritativa. Cliente interpola a apresentação.
3. **LAN é requisito**: testar singleplayer e LAN com segundo cliente observando. O dono e os observadores devem ver estados coerentes.
4. **Vanilla fallback**: quando estado/payload não chegar, entidade for removida ou renderer custom falhar, voltar à pose/renderização vanilla sem travar.
5. **Não substituir AvatarRenderer inteiro sem prova**: preservar skin, slim/default arms, armadura, capa, elytra, itens nas mãos, nameplate e compatibilidade com outros mods.
6. **Animação determinística**: usar tempo/estado sincronizado e interpolação; evitar animação baseada em relógio local não sincronizado para eventos de gameplay.
7. **GeckoLib é opção, não premissa**: comparar GeckoLib com animação procedural/Minecraft model parts. Adotar GeckoLib apenas se a integração for declarada, compatível com 26.3 e trouxer benefício claro sem trocar o renderer do jogador.
8. **Sem commit de código incompleto**: cada parte só pode ser commitada depois de compilar, passar os testes definidos e ser revisada. Commits devem ser pequenos e não incluir alterações antigas do usuário.

## Ordem e dependências

| Parte | Entrega | Dependência | Prioridade |
|---|---|---|---|
| 00 | Auditoria visual, arquitetura e contrato de estados | nenhuma | bloqueadora |
| 01 | Preparação e animação de arremesso do jogador | Parte 00 | alta |
| 02 | Animação de voo de ida do tridente + pose do jogador | Partes 00–01 | alta |
| 03 | Retorno do tridente e captura na mão | Parte 02 | alta |
| 04 | Impacto, espera no bloco/entidade e recuperação | Partes 02–03 | média |
| 05 | Arremesso carregado, wind-up, variações e feedback | Partes 01–04 | média |
| 06 | Riptide, Channeling, raio, sentinela e animações especiais | Parte 00 | média/baixa |
| 07 | Polimento, compatibilidade, performance e QA LAN | Partes 01–06 | bloqueadora de release |

## Protocolo de verificação por parte

Para cada parte, seguir sempre esta sequência:

1. **Especificar**: listar estados, gatilhos, transições, dono do estado e efeitos visuais esperados.
2. **Inspecionar**: localizar classes, mixins, renderers, payloads e APIs exatas da versão 26.3; não programar por suposição.
3. **Prototipar**: construir apenas a menor animação daquela parte, com fallback vanilla.
4. **Compilar**: executar `gradle build`; resolver todos os erros antes de seguir.
5. **Smoke test**: iniciar `runClient`, carregar recursos, abrir mundo e verificar ausência de erro Mixin/render.
6. **Teste funcional**: verificar gatilhos, interrupções, remoção de entidade, mudança de dimensão e estados inválidos.
7. **Teste LAN**: jogador A executa; jogador B observa. Verificar consistência, atraso e desaparecimento de estados.
8. **Regressão**: confirmar que dano, velocidade, Loyalty, Channeling, Riptide, recall, inventário e voo G continuam intactos.
9. **Revisão da parte**: registrar evidências, limitações e decisão (aprovada / corrigir / bloquear). Só então iniciar a próxima.
10. **Documentar**: atualizar a parte, o histórico e este índice. Commit apenas após aprovação explícita dos critérios da parte.

## Decisões ainda abertas (não presumir)

- Estilo final: realismo cinematográfico, Marvel, Minecraft estilizado ou mistura.
- Ferramenta por entrega: Blockbench para rigs/keyframes low-poly; Blender para cenas/rigs complexos; GeckoLib para animação in-game se a integração for comprovadamente adequada.
- Se haverá animações exclusivas por skin/modelo de tridente ou um conjunto compartilhado.
- Se efeitos cosméticos (trails, partículas, som) serão configuráveis individualmente.

## Arquivos relacionados

- [[Chamado do Mar - Animacoes - Parte 01 - Fundacao e Arremesso]]
- [[Chamado do Mar - Animacoes - Parte 02 - Voo e Retorno]]
- [[Chamado do Mar - Animacoes - Parte 03 - Captura e Combate]]
- [[Chamado do Mar - Animacoes - Parte 04 - Impacto e Recuperacao]]
- [[Chamado do Mar - Animacoes - Parte 05 - Carga e Variacoes]]
- [[Chamado do Mar - Animacoes - Parte 06 - Habilidades Especiais]]
- [[Chamado do Mar - Animacoes - Parte 07 - QA e Polimento]]
- [[Manual Loyalty - Arremesso Carregado e Voo (v3.5.0)]]
- [[Chamado do Mar - Historico de Versoes]]

## Estado do roadmap

- [x] Estrutura e critérios gerais escritos e verificados.
- [x] Parte 00 — auditoria de arquitetura e contrato de estados.
- [ ] Parte 01 — preparação e arremesso.
- [ ] Parte 02 — voo de ida.
- [ ] Parte 03 — retorno e captura.
- [ ] Parte 04 — impacto e recuperação.
- [ ] Parte 05 — arremesso carregado e variações.
- [ ] Parte 06 — habilidades especiais.
- [ ] Parte 07 — QA, polimento e release.

**Regra:** este documento é um plano, não uma autorização para implementar todas as partes de uma vez. Trabalhar uma parte por vez e verificar cada uma.



- [[Chamado do Mar - Animacoes - Parte 00 - Auditoria e Arquitetura]]


