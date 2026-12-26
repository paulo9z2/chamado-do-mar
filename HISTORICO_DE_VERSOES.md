# Chamado do Mar — Histórico de Versões (cópia git)

> Sincronizado do arquivo-mestre do Obsidian: cofre pj\Projetos\Manual Loyalty\Chamado do Mar - Historico de Versoes.md
> (a cada release, o script/manual atualiza esta cópia antes do commit — regra do sir, 03/12/2026)

# Chamado do Mar — Histórico de Versões

> **Regra (Paulo, 11/30/2026)**: a cada update do mod, registrar aqui — versão, data, o que mudou, caminho do Jar, bugs conhecidos. Se algo quebrar, a causa fica aqui.
> Arquivo-mestre: `cofre pj\Projetos\Manual Loyalty\Chamado do Mar - Historico de Versoes.md` (cópia de trabalho em `Downloads\trident mod\`).

---

## v3.5.0 — 23/12/2026 — Wind-up na tecla remapeada + voo junto com o tridente

- **Wind-up na tecla remapeada (1ª e 3ª pessoa)**: novos mixins client (`chamado_do_mar.client.mixins.json`, ambiente `client`): `FirstPersonHandsAndItemsMixin` (`useItemRemainingTicks`), `AvatarRendererMixin` (`isUsingItem`, `useItemHand`, `ticksUsingItem`, `ArmPose.THROW_TRIDENT`) e `IsUsingItemMixin` (troca o modelo para `*_throwing.json` nos 4 estilos e vanilla). No modo botão direito (e com a tecla de voo pressionada), continua o wind-up vanilla sem interferência.
- **Voo junto com o tridente (`TridentFlightManager`)**:
  - **Ativação**: segurar a tecla de voo (`FLIGHT_KEY`, padrão `G` = `InputConstants.KEY_G`/scancode `10`) ao soltar o botão direito após a carga mínima (ou ao soltar a keybind de carregamento remapeada). O cliente envia `FlightKeyPayload(held)` e o servidor valida e controla tudo (singleplayer e servidor dedicado).
  - **Movimento e colisão**: servidor acompanha o tridente logo atrás (`tridentFlightFollowDistance`, padrão `1.2` blocos) via `ClientboundSetEntityMotionPacket` + `needsSync` (a colisão normal do jogador impede atravessar blocos) e reseta `resetFlyingTicks()` contra kick de voo em servidor dedicado.
  - **Animação visível para todos**: `startAutoSpinAttack(maxTicks, 0.0F, ItemStack.EMPTY)` ativa `LIVING_ENTITY_FLAG_SPIN_ATTACK` (sincronizado pelo vanilla para outros jogadores). `LivingEntityMixin` cancela `checkAutoSpinAttack` durante o voo (sem bounce `-0.2` nem dano acidental de Riptide) e `LivingEntityAccessor` limpa tudo ao encerrar.
  - **Dano de queda**: cancelado durante o voo e no primeiro pouso depois dele (`PENDING_FALL_IMMUNITY`), voltando ao normal em seguida (ou ao entrar em água, escada, criativo/voo, Elytra, morte, desconexão ou troca de dimensão).
  - **Encerramento**: ao acertar bloco (`AbstractArrowMixin` `RETURN`, respeitando modo sólido), acertar entidade (`ThrownTridentMixin`), iniciar retorno (`manualLoyalty$recall` ou `dealtDamage`), tridente sumir, timeout (`tridentFlightMaxDurationTicks`, padrão `100` ticks / 5 s), morte, desconexão, troca de dimensão, passageiro/espectador ou bloqueio/distância excessiva.
- **Config (`ChamadoDoMarConfig` + YACL)**: `tridentFlight` (padrão `true`), `key.chamado_do_mar.flight` (padrão `G`), `tridentFlightMaxDurationTicks` (`20`–`200`, padrão `100`), `tridentFlightFollowDistance` (`0.5`–`3.0`, padrão `1.2`). Grupo "Voo junto com o tridente" na aba "Arremesso Carregado" com traduções `pt_br`/`en_us`.
- **Jar**: `chamado_do_mar-3.5.0.jar` — 277.728 bytes, sha256 `39333480cb2b775ba8f847c22aa20228aff406cf249bd84151b9bb8bf2c3d5be`. Build `BUILD SUCCESSFUL` (Gradle 9.7.1, JDK 25, fabric-api 0.161.0+26.3).
- **Instalado**: perfil Modrinth `teste do babab` (`3.4.0` arquivada em `mods/retirado-do-perfil/3.4.0-2026-12-23/`; sha256 verificado = build). Cópia em `artefatos/`.
- **Revisão (23/12, commits separados)**: `499ad34` v3.3.2, `c1ee107` v3.4.0, `c99acc9` v3.5.0, `10496ce` correções da revisão (teto/velocidade/trava em parede no voo, dono/elytra/criativo, imunidade de pouso por dimensão e tempo, dono ignorado pelo tridente em voo, carga mínima de 10 ticks na keybind, limpeza de `RMB_CHARGERS`, filtro de contexto/braço no modelo `throwing`) e `73b7e01` polida `/unslop`.
- **Polida /unslop**: HUD de carga com 4 marcas em vidro-do-mar (`#83BFC4`, cheio `#D9EEEF`) sobre fundo neutro, sem neon; textos pt/en da config mais diretos, sem caixa alta nem exclamação; README com o voo.
- **Build final (pós-revisão/polida)**: `chamado_do_mar-3.5.0.jar` — 282.014 bytes, sha256 `24a5000e25797e828776bf75d01127293074cf415e053c2b32a4f085971f3b0d`.
- **Instalado no perfil (23/12, 19:37)**: perfil Modrinth `teste do babab`. O jar anterior (v3.5.0 pré-revisão, 277.728 B, sha256 `39333480…`) foi arquivado em `mods/retirado-do-perfil/3.5.0-2026-12-23/`; o jar final foi copiado de `build/libs/` para `mods/` e o **sha256 instalado confere** (`24a5000e…`, 282.014 B). `unzip -tq` sem erros e `fabric.mod.json` com `id: chamado_do_mar`, `version: 3.5.0`. Mods ativos no perfil: chamado_do_mar, fabric-api 0.170.0+26.3, fabric-language-kotlin 1.14.4, hotwire 0.9.8.2, YACL 3.9.7+26.3, zoomify 2.17.2. O jogo não foi aberto — **teste in-game segue pendente**.
- **Validado in-game (23/12, noite — Paulo)**: teste no perfil `teste do babab` aprovado — "ta tudo ok". Critérios cobertos: arremesso sem a tecla igual ao anterior, voo com `G` + pouso sem dano, queda normal depois do pouso, HUD e aba "Arremesso Carregado" do `/cmdm`, wind-up na tecla remapeada e encerramento do voo. **v3.5.0 fechada.**

## v3.4.0 — 23/12/2026 — Arremesso carregado do tridente (força + precisão + HUD + keybind)

- **Feature**: mecânica de arremesso carregado para o tridente (`chargedThrow`, padrão ON), compatível com o comportamento vanilla quando desligada, em arremessos rápidos (10 ticks) ou ao usar Riptide.
- **Comportamento**:
  - **Botão direito (padrão)**: após o threshold vanilla de 10 ticks, continuar segurando acumula carga em 4 níveis (0.0→1.0). A força/velocidade sobe proporcionalmente de `2.5` (vanilla) até `2.5 * chargedThrowMaxForceMultiplier` (padrão `1.25x` = `3.125`), e o spread/desvio (`inaccuracy`) cai de `1.0` até `0.0` (mira reta).
  - **Keybind separada**: se `Carregar Arremesso` (`CHARGE_KEY`, default `MOUSE_BUTTON_RIGHT`) for remapeada para outra tecla, segurar essa tecla carrega imediatamente e soltar dispara o arremesso carregado (sem interferir no botão direito, que segue 100% vanilla).
  - **Feedback**: barra segmentada de 4 níveis abaixo da mira (`ChargedThrowHud`), chime sutil (`TRIDENT_RETURN`) ao atingir 100% e burst de partículas (`ELECTRIC_SPARK`/`BUBBLE_POP`) para carga ≥ 25%.
- **Arquivos novos**: `ChargedThrowHelper`, `ChargedThrowPayload`, `ChargedThrowManager`, `ChargedThrowHud`.
- **Modificados**: `ChamadoDoMarConfig` (+5 campos + sanitize c/ `Double.isFinite`), `TridentItemMixin` (`@Redirect` em `Projectile.spawnProjectileFromRotation`), `ChamadoDoMar` (payload/tick/disconnect), `ChamadoDoMarClient` (`CHARGE_KEY`, state machine RMB vs keybind separada, HUD), `ChamadoDoMarConfigScreen` (nova aba "Arremesso Carregado"), `lang/pt_br.json` e `lang/en_us.json`, `fabric.mod.json`, `README.md`, `gradle.properties`.
- **Jar**: `chamado_do_mar-3.4.0.jar` — 261.506 bytes, sha256 `96189031afc42e7dc00f8cb4c59560b1ea44b97cc904e15b525f74ac627e9df5`. Build `BUILD SUCCESSFUL` (Gradle 9.7.1, JDK 25, fabric-api 0.161.0+26.3).
- **Instalado**: perfil Modrinth `teste do babab` (`3.3.2` arquivado em `mods/retirado-do-perfil/3.3.2-2026-12-23/`; sha256 verificado = build). Cópia em `artefatos/`.
- **Pendente (teste in-game)**: conferir (1) arremesso rápido RMB = vanilla, (2) segurar RMB > 10 ticks = barra abaixo da mira + chime + arremesso mais forte/reto, (3) remapear tecla de carga e testar separado do RMB, (4) Riptide e troca de slot/GUI durante carga, (5) aba "Arremesso Carregado" no menu `/cmdm`.

## v3.3.2 — 23/12/2026 (Buffy) — Qualidade/robustez: sanitize completo + textos 4 modelos + YACL no perfil de teste

- **Contexto**: sessão 23/12 (sir: "hoje iremos melhorar o mod" + perfil Modrinth `teste do babab`). Diagnóstico do perfil: só `chamado_do_mar-3.3.1.jar` + `fabric-api-0.170.0+26.3.jar` — **sem YACL** (o menu `/cmdm` não abria; só restava editar o JSON à mão).
- **Config (`ChamadoDoMarConfig.sanitize`)**: agora limita também `sentinelAnchorRadius` (4–24), `sentinelMaxChaseBlocks` (8–48), `autoKillIntervalTicks` (5–40) e `maxSentinelsPerPlayer` (1–10), e protege contra `autoKillMode`/`autoKillMobFilter` nulos (JSON editado à mão não quebra mais menu/sentinela).
- **Textos/docs**: comando citado no menu do teleporte era `/ml tp` → `/cmdm tp` (pt_br e en_us); exclusividade dos modelos "três" → "quatro" (mjolnir3D); descrição do Percy corrigida (arcos na haste/guarda, v4 voxelizado); `fabric.mod.json` e `README.md` agora listam os **4 modelos** (inclui Percy).
- **Perfil `teste do babab`**: instalado `yet_another_config_lib_v3-3.9.7+26.3-fabric.jar` (mesmo dos outros perfis) → menu `/cmdm` e tecla U funcionam; 3.3.1 arquivado em `mods/retirado-do-perfil/3.3.1-2026-12-23/`; 3.3.2 instalado (sha256 = build).
- **Jar**: `chamado_do_mar-3.3.2.jar` — 242.768 bytes, sha256 `d1cbf43fd91c31bc93bf5e19a21686f3716435d689775ee4b51cca83c4c3e66e`. Build `BUILD SUCCESSFUL` (Gradle 9.7.1, JDK 25, fabric-api 0.161.0+26.3). Cópia em `artefatos/`.
- **Pendente (teste in-game do sir)**: abrir o jogo no perfil `teste do babab`, conferir tecla U / `/cmdm config`, modelo Percy v4 (3.3.1) e teleporte (`/cmdm tp`).

## v3.3.1 — 04/12/2026 (KATIE) — PERCY v4 voxelizado do Blender (geometria REAL do modelo, não mais caixas manuais)

- **Contexto**: no jogo o tridente 3.3.0 "ta quadrado e nada parecido com o modelo do blender" (feedback do sir, 04/12). Causa: as 29 caixas eram **paramétricas manuais** — só imitavam o V4, não eram ele.
- **Pipeline novo (determinístico, 2 passos)**:
  1. `scripts/percy_v4_voxelize.py` — roda no Blender 4.5.10 headless: avalia a cena do V4 (lâminas/asa = curvas varridas reais, haste/pescoco/boss/colar = analíticos) num grid **0.25 un** → RLE + merge por tag de região → `scripts/spec_v4_solid.json` (202 caixas metálicas por tag + 4 de glow; 2.511 células testadas, 0 falha; 1,5–2 min CPU, zero GPU — sir jogando sem impacto).
  2. `scripts/percy_v4_full_gen.py` — gera os 4 artefatos a partir do spec + partes paramétricas finas (colar de bronze 4 braços, anel do pomo 4, anel de energia do pescoço 8 links, 3 veias, 3 pontas-glow) = **228 partes** (18 glow).
- **Cores por região** (tag no voxelizador, sem ambiguidade): lâminas = aço forjado (0.38,0.40,0.45), haste/guarda/pescoco/boss = aço escuro (0.20,0.21,0.24), colar/anel do pomo = bronze, núcleo/veias/anel/pontas = ciano emissivo (glow layer + light_emission=15 no item).
- **Layout UV redimensionado** (o 256² antigo não cabia 228×6 faces): item = grade de células 2×2 px (UV no pixel central, mip-safe); entity = 1 slot por parte (caixas finas 2 px — as 6 faces UV caem nelas; packing por prateleira). Verificado por pixel (16 cores = 4 bases × 4 sombreamentos, sem vazamento entre células).
- **Fix do tilt no thrown**: o 3.3.0 colocava o ângulo das laterais no eixo Y do PartPose (twist ~nulo, por isso "quadrado" no voo); agora no eixo Z com sinal espelhado (`rz_entity = -rz_item`), origem mapeada — as laterais inclinação ±14° de verdade.
- **Pitfall**: o boss (esfera r 0.46) fica **inteiro dentro** do cone do pescoco na altura dele → tag "boss" vira 0 caixas (absorvido por "pescoco", mesma cor escura — correto). O colar (toro fino) só voxeliza em 4 células diagonais → filtro de volume ≥ 2 descarta → **colar virou paramétrico** no gerador.
- **Jar**: `chamado_do_mar-3.3.1.jar` — 242.642 bytes, sha256 `7e5a9c6232103c326c9213a03cee289617e1e9df90123de50acb790d33b10031`. Commit `4cec39e`, tag `v3.3.1`.
- **Verificado (jar)**: 228/228 elements nomes únicos nos 2 JSONs, 108 faces c/ light_emission (18 glow × 6), `PercyTridentModel.class` c/ refs das partes novas (neckring_*, vein_*, tip_*), version=3.3.1, textura 256².
- **Ambiente de build (novo)**: terminal nativo sem wrapper — build via `C:\Users\9z2.pj\tools\gradle-9.7.1\bin\gradle.bat` + `JAVA_HOME=C:\Users\9z2.pj\tools\jdk25` (builds anteriores rodavam em container Docker que tinha Java; o cache `~\.gradle` sobreviveu no host → build incremental 14 s).
- **Instalado 04/12 04:10**: perfil Modrinth `Fabric 26.3 (1) (1)` — jogo confirmado parado (0 processo java), 3.3.0 arquivado em `mods\retirado-do-perfil\3.3.0-2026-12-04\`, sha256 do jar instalado = sha do build ✓.
- **Pendente (teste in-game do sir)**: conferir in-hand (silhueta do V4 de verdade agora) + voo (tilt das laterais + glow layer).

## v3.3.0 — 03/12/2026 (KATIE) — PERCY v4 "Elétrico" no mod (vencedor do torneio 3D)

- **Escolha do sir (03/12)**: entre as 5 variants do torneio Blender (v3.3.0-dev acima), **V4 "Elétrico" venceu** ("saiu melhor entre todos").
- **Conversão 3D→item**: modelo do Blender (curvas varridas) → 29 partes de box paramétricas via **`scripts/percy_v4_gen.py`** (novo, no repo, determinístico — regenera os 4 artefatos). Traços do V4 preservados: **pomo = núcleo de energia** (glow) em gaiola de bronze, **veias cianas** ao longo das 3 lâminas, **5 anéis de energia** (4 haste + pescoço, rotações 0/30/-30/45°), **guarda angular** (asas em degrau subindo), lâminas ±14°.
- **Artefatos**: `trident_percy.json` + `trident_percy_throwing.json` (29 elements, 12 glow c/ light_emission, idênticos entre si), `PercyTridentModel.java` (entity: 29 partes espelhadas, GLOW_PARTS=12, camadas solid+glow), `trident_percy.png` 256² (2 layouts UV: células p/ item + box-UV padrão p/ entity; verificado por pixel).
- **Jar**: `chamado_do_mar-3.3.0.jar` — 215.366 bytes. Verificado no jar: 29/29 elements nomes únicos, refs de glow no class, version=3.3.0, textura 256² ciano no UV certo.
- **Instalado 03/12 22:30**: perfil Modrinth `Fabric 26.3 (1) (1)` (3.2.1 arquivado em `mods\retirado-do-perfil\3.2.1-2026-12-03\`). Sem jogo em execução na troca.
- **Git**: repo `Downloads\trident mod\chamado-do-mar` (git 2.56.1) — histórico de versões completo agora também em `HISTORICO_DE_VERSOES.md` no repo (cópia do arquivo-mestre do Obsidian).
- **Pendente (teste in-game do sir)**: conferir in-hand + voo (veias/anéis no glow layer) + pomo glowing.

## v3.3.0-dev — 03/12/2026 (KATIE) — Modelagem 3D real: 5 variants no Blender (loop autônomo)

- **Contexto**: v3.2.1 rejeitado in-game pelo sir — "está todo quadrado, como se vc tivesse só colocado blocos e rotacionado". Pedido: **modelo 3D de verdade, modelado com curvas e detalhes**, por seções; até **5 variants**; cada uma → print no Discord (front + hero 3/4) + avaliação VLM local (cloud em 503; minicpm-v livre) + anotar aqui. Sir escolhe a vencedora quando chegar em casa; depois definimos o caminho pro mod.
- **Mandato (03/12)**: modo autônomo total (sir ausente; clicks e modelo local de imagem livres). Arquivos: `Desktop\Percy-3D\<NN>-<nome>\` (script + .blend + renders).
- **Técnica**: Blender 4.5.10 headless. Geometria real: lâmina = outline Bézier 2D fechado varrido com perfil elíptico (seção de lente) + curva de taper (ponta afiada); guarda = arco/ala Bézier com bevel; haste cônica torneada; energia = curvas com bevel + esferas emissivas. Câmera hero 3/4 + front, EEVEE Next 96 samples, 1024×1280.
- **Pitfall novo**: `primitive_torus_add` **perdeu o parâmetro `arc` no 4.5** (TypeError) — semi-torus → substituir por curva poligonal em arco com bevel.

### Variants

- **V1 "Filme Clássico"** (`01-filme-classico/`) — ✅ 27 objetos; lâminas aço c/ taper, guarda arco c/ asas p/ cima + bolas, colares bronze, arcos ciano + tips glow. minicpm-v: "tridente reconhecível, 3D modelado, não blocos" ✓; gaps: contraste (gunmetal some no fundo), guarda simples.
- **V2 "Artemision"** (`02-artemision/`) — ✅ bronze + ouro, guarda com **asas de verdade** (placa c/ silhueta alada + entalhes de penas + bolas douradas nas pontas), lâminas em S, soquetes ornamentais. 1ª render: asas "lidas" como barras (VLM) → outline refeito (10 pts, entalhes) + placa mais grossa + re-render. minicpm-v pós-fix: **9/10 de semelhança c/ escultura bronze clássica, "sem defeitos notáveis"** (asas em ângulo 3/4 ainda leem finas; de frente mostram melhor).
- **V3 "CG do Filme"** (`03-cg-filme/`) — ✅ aço forjado, guarda **angular** (cantos vivos, vector handles), lâminas concavas tipo navalha, iluminação cinematográfica (key quente + rim frio, Filmic). 1ª render: **energia invisível** (Filmic desaturou + emissão fraca) → fix: **veias de energia** (núcleo ciano varrido ao longo do eixo de cada lâmina), arcos grossos, emissão 22. VLM pós-fix: energia forte e viva ✓, "semelhança significativa" com os filmes; gap: detalhes texturais (naturalidade).
- **V4 "Elétrico"** (`04-eletrico/`) — ✅ energia dominante: veias grossas, 5 arcos grandes, **pomo = núcleo de energia** em gaiola de bronze, **luz ciana point** iluminando o metal de dentro p/ fora, Standard (preserva saturação). VLM fadigou (sem resposta limpa) — ver print; expectativa: o mais "carregado" do grupo.
- **V5 "Rei do Oceano"** (`05-rei-oceano/`) — ✅ prateado + ouro, lâminas finas e longas, guarda **S-curve graciosa** (asas subindo), pomo **pérola**, 3 anéis finos de ouro, energia ciano-branco sutil, high-key. VLM: "elegante e real, asas em curvas suaves, pomo perloide", **elegância 8-10**; gap: falta de detalhe na guarda.
- **Comparativo**: `Percy-3D/comparativo_v1_v5.png` (5 fronts lado a lado).
- **Pendente**: sir escolhe a vencedora quando chegar → definimos o caminho pro mod (voxelização densa p/ item model 3D e/ou bake p/ textura).

## v3.2.1 — 03/12/2026 (KATIE) — Redesign PERCY: variant B "Filme" (v1 rejeitado → redesign → export → jar)

- **Contexto**: modelo v1 (no jar 3.2.0) rejeitado visualmente pelo sir ("não tem nada a ver" com o tridente dos filmes).
- **V2 via Claude** (prompt: `Anexos/percy-modelo-blender/prompt-claude-percy-v2.md`, entrega: `Downloads\files (1)`): auditoria KATIE **8/8 OK** — script executado no Blender 4.5.10 (cena vs spec desvio 2e-06), spec entregue == gerado byte a byte, desvios documentados. **MAS design = v1 repintado: IoU silhueta v1×v2 = 0.890** (causa: meu prompt over-especificou dimensões do v1).
- **Decisão do sir (03/12)**: opção A (KATIE faz o redesign) + "modo autônomo" + VLM local pra eu avaliar (nuvem vision em 503).
- **VLM local subido**: `minicpm-v` (8B, 5.5GB) no Ollama 0.40.16 (server `ollama serve` background). **Calibração**: contagem de pontas errada (disse 4, são 3 — contou o glow) → usado só p/ julgamento qualitativo; ground truth geométrico via análise de pixels. **Veredito A×B: variant B** ("pontas mais dramáticas + aura visível" — leitura própria: ±24° abre a silhueta; serretas do A adicionavam ruído).
- **Variant B "Filme" (24 partes)**: fork do spec Claude v2 (pivôs espelhados, anéis em lacunas) + laterais **±24°** (eram 12°), razão ponta central:laterais **2.18x** (9.6 vs 4.4 un; regra Artemision), **pescoço** (neck 2.6² c/ espaço negativo entre guarda e pontas), guarda **alargada** (7.6 un, sem serretas), 7 glow. **Bug pego no export**: nomes das laterais saíram com f-string literal duplicada (6 partes c/ 2 nomes) → quebraria `addOrReplaceChild` (só a ponta sobrevivendo) + crash na glow layer; corrigido no design script + assert de nomes únicos no auto-check.
- **Jar**: `chamado_do_mar-3.2.1.jar` — 214.809 bytes, sha256 `3a92b986c780cd56552b6be19d93935832ce00c4692c0ff65d659c0055926710`. Commit `6d09789`.
- **Verificado (jar)**: `PercyTridentModel.class` + 2 JSONs de item c/ **24 elements, nomes únicos, rotações single-axis [-30,-24,24,30,45]** + textura 256² + `items/trident_percy.json` (data-driven) + fabric.mod.json version=3.2.1 + refs de glow no class (7 partes).
- **Instalado 03/12 19:34**: perfil Modrinth `Fabric 26.3 (1) (1)` (3.2.0 arquivado em `mods\retirado-do-perfil\3.2.0-2026-12-03\`; sha do jar instalado = sha do build ✓). Sem jogo em execução na troca.
- **Pendente (teste in-game do sir)**: ligar "Modelo 3D do tridente do Percy (filmes)" no config e conferir in-hand + voo + glow — **agora é o redesign B**.
- **Dossiê**: `Anexos/percy-modelo-blender/audit-v2-claude.md` + `Anexos/percy-modelo-blender/v3/` (design script, export v3, specs A/B, renders, textura).

## v3.2.0 — 03/12/2026 (KATIE) — Estilo PERCY (tridente Poseidon dos filmes) + fix persistência NBT

- **Natureza**: feature visual (4º estilo 3D) + correção de bug ALTO da auditoria Codex v3.1.2.
- **PERCY — tridente do Poseidon dos filmes** (opção A do briefing de design): 3 pontas com taper (central mais alta), guarda com asas, shaft gunmetal com 2 anéis bronze, pomo bronze + **4 arcos de energia ciano** ao redor do shaft e na guarda (camada emissiva Warden — `light_emission` no item, glow layer translúcido no thrown).
  - **Pipeline**: modelado no **Blender 4.5** (`Anexos/percy-modelo-blender/percy_design.py` — 22 partes cube-based, spec JSON) → exportador (`percy_export.py`) gera textura 256px (1 texel = 1 unidade MC, UV grid automático), 2 JSONs de item (26.x: `texture_size` + rotação single-axis) e `PercyTridentModel.java`.
  - **Convenção verificada empiricamente** contra o LoyalTridentModel (provado em jogo): item→entity `x-8 / K-y / z-8` (K = topo da guarda), **rotação com sinal espelhado** (rad), ponta em -Y no entity.
  - **Renderer**: scale 0.89 (comprimento aparente = modelo Poseidon) + glow layer. Estilo via `percy3D` no config (exclusivo com os demais, como Mjolnir/Stormbreaker).
- **Fix persistência (auditoria ALTO)**: estados custom do tridente (`MANUAL_WAITING`, `SENTINEL_ACTIVE`, cooldown e alvo de combate) agora salvos/restaurados no NBT da entidade (`ThrownTridentMixin` → `addAdditionalSaveData`/`readAdditionalSaveData`, API `ValueOutput`/`ValueInput` do 26.3). Antes: tridente em retorno voltava a "aguardando" após descarregar de chunk; sentinela perdia o alvo. Ao restaurar sentinela sem alvo válido → volta a aguardar (validação pedida na auditoria).
- **Jar**: `chamado_do_mar-3.2.0.jar` — 214.597 bytes, sha256 `9d0dc2a233d0cec71a08...` (completo no backup). Commit `dc704c3`.
- **Verificado (jar, 13/13)**: `PercyTridentModel.class` + 2 JSONs de item + textura 256x256 + `items/trident_percy.json` (data-driven) + lang pt/en com `percy3D` + config/enum com PERCY + hooks de persistência no bytecode do mixin + toggle com `trident_percy`.
- **Instalado**: perfil de teste `Fabric 26.3 (1) (1)` (o sir joga em perfil diferente — nada mexido nele). 3.1.2 arquivado em `retirado-do-perfil\3.1.2-2026-12-03\`.
- **Pendente (teste in-game do sir)**: ligar "Modelo 3D do tridente do Percy (filmes)" no config e conferir in-hand + voo + glow.
- **Backup**: `cofre pj\Backups\Chamado do Mar v3.2.0 - backup seguranca 2026-12-03.zip`.

## v3.1.2 — 02/12/2026 (KATIE) — P1 VISUAIS (2ª): corrige o bug de orientação do v3.1.1

- **Natureza**: correção do bug confirmado no teste in-game do sir (02/12 — "tridente ao contrário + skins ao contrário; vanilla ok"). **Causa raiz**: premissa errada do v3.1.1 ("modelo custom ponta em -Y") — o modelo é ponta em **+Y**, mesma convenção do vanilla (pommel y=1..2.6, spike/prong_tip y=25..27; igual no 3.0.0 e 3.1.1).
- **Jar**: `chamado_do_mar-3.1.2.jar` — 202.571 bytes, sha256 `91aec67da9e9c34edbe5f082bde7a9cab0f45b4426de02a028edcfce28dc8508`. Commit `1e5e7a0`.
- **F1 — voo**: removido o `if (model != vanillaModel) rotateDegrees(Axis.XP, 180)` do `LoyalTridentRenderer.submit()`. Renderer custom volta a usar a pose base idêntica à do vanilla (`YP yRot-90` / `ZP xRot+90`) → ponta à frente no voo, textura na vertical correta.
- **F2 — wind-up 1ª pessoa**: `Z 180 → 0` nos 3 `*_throwing.json` (righthand `[-25,-80,0]`, lefthand `[-25,90,0]`) — Z+180 herdado do 3.0.0, nunca fez sentido com o modelo (era a queixa "palico de ponta pra trás" de 04/10/v1.3.7).
- **F3 — multiplayer (sem código)**: modelo/interações são client-side — 2º player precisa do mod no client + estilo ligado (ver bug report). Server-side (sentinela/loyalty) já funciona pra todos.
- **Verificado (jar)**: bytecode sem `XP(180)`; 3 throwing JSONs com Z=0; emissive/glow intactos.
- **Instalado 02/12 14:24** no perfil de teste `Fabric 26.3 (1) (1)` (3.1.1 arquivado em `backups\v3.1.2-2026-12-02\perfil-teste-antes-da-troca\`; jar 3.1.1 removido do mods p/ evitar conflito de mod id).
- **Pendente (entrega)**: teste in-game no perfil de teste — (1) voo de ponta à frente (1ª+3ª pessoa), (2) wind-up 1ª pessoa ponta à frente + textura vertical correta, (3) glow no escuro sem regressão, (4) drop pro 2º player com mod instalado.
- **✅ TESTE IN-GAME PASSOU (sir, 02/12)**: os 4 gates confirmados pelo sir ("tudo certo passou"). P1 visuais encerrados.
- **Backup**: `cofre pj\Backups\Chamado do Mar v3.1.2 - backup seguranca 2026-12-02.zip` (projeto completo, src já com o fix) + jar em `cofre pj\Projetos\Manual Loyalty\artefatos\`.

## v3.1.1 — 01/12/2026 (KATIE) — P1 VISUAIS: display do arremesso + emissive no thrown

- **Natureza**: as 2 pendências visuais do MOC (abertas desde 04/10 — v1.3.7). Stormbreaker **estacionado** pelo sir (decisão 01/12); Mjolnir/Stormbreaker sem glow (não têm design emissivo no item).
- **Jar**: `chamado_do_mar-3.1.1.jar` — 202.624 bytes, sha256 `9657a036c06811d3a55f502c5582738084c67527674d73d0c68f92437a469e65`. Commit `831af5e`.
- **Instalado 01/12 20:10** no perfil `Fabric 26.3 (1) (1)` (jogo fechado; hash build↔perfil idêntico; jar 3.1.0 arquivado em `backups\v3.1.0-2026-12-01\perfil-antes-da-troca\`).
- **Fix 1 — Display do arremesso (o "palito" de ponta pra trás):** os 3 modelos custom (Poseidon, Mjolnir, Stormbreaker) constroem a **ponta em -Y** e o pomo em +Y — o oposto do vanilla. Validado em bytecode 26.3: `TridentModel` vanilla tem o `pole` em y=**2..27** (ponta +Y) e a `base` em y=0 (pomo embaixo), e o `ThrownTridentRenderer` vanilla usa exatamente as rotações do nosso renderer (`yRot-90` / `xRot+90`) → convenção = **ponta +Y = sentido do voo**. Correção: `poseStack.rotateDegrees(Axis.XP, 180)` no `LoyalTridentRenderer.submit()` para modelos não-vanilla (rigida, sem mirror — rotação global preserva geometria/UVs/poses locais). O tridente arremessado agora voa de ponta à frente; Mjolnir (cabeça em -Y, scale 0.25) e Stormbreaker (lâmina em -Y) herdam o mesmo fix.
- **Fix 2 — Emissive no thrown (Poseidon):** pattern do `WardenRenderer` 26.3 (decompilado): camada glow = **ModelPart separado** com só as partes brilhantes, submetida com `RenderTypes.entityTranslucentEmissive(texture)` (translúcido sem luz). `LoyalTridentModel`: mesh extraído p/ `buildMesh()` (dois bakes a partir do mesmo desenho) + `GLOW_LAYER` + `createGlowLayer()` via `PartDefinition.retainPartsAndChildren(GLOW_PARTS)`; partes glow = as com `light_emission` no item (ring=6, guard=3, spike_lo/spike_hi/prong_l/prong_r/prong_tip_l/prong_tip_r=15). Layer registrada no `ChamadoDoMarClient` (GLOW_LAYER ao lado do LAYER). Glow submetido **depois** do corpo, mesmo pose, só quando não-foil.
- **APIs 26.3 novas aprendidas:** `submitModel(model, state, pose, RenderType, lightU, lightV, overlay)` (overload RenderType em `OrderedSubmitNodeCollector`); `Model(ModelPart, Function<Identifier,RenderType>)` — o Identifier é a **textura**, não layer; `ModelPart$Cube` **sem** layer por cubo (então glow por segundo ModelPart, não por layer no mesh); `PartDefinition.retainPartsAndChildren(Set)` (destrutivo no builder); `LayerDefinition.create(mesh, w, h)`; `ModelLayers` → `context.bakeLayer` por layer location.
- **Pendente (entrega)**: teste in-game — (1) tridente voando **de ponta à frente** (Poseidon + Mjolnir + Stormbreaker), (2) glow das pontas/anel visível no escuro (Nether/caverna), (3) parâmetros: se o glow ficar forte demais, o alpha do `entityTranslucentEmissive` é o próximo botão.
- **⚠ BUG CONFIRMADO (teste in-game 02/12, sir)**: "tridente ao contrário + skins ao contrário; tridente vanilla ok". **Causa**: premissa do Fix 1 estava **errada** — os modelos custom constroem a ponta em **+Y** (pommel y=1, spike/prong_tip y=25..27 — MESMA convenção do vanilla; verificado nos JSONs do 3.0.0 e 3.1.1), não em -Y. O `XP(180)` no renderer (aplicado só a modelos non-vanilla, pose base = idêntica à do vanilla) inverte o tridente no voo e a textura. Detalhe + plano de correção (v3.1.2: remover XP(180) + zerar o Z+180 herdado do wind-up desde 3.0.0): `Chamado do Mar - Bug Report v3.1.1 (2026-12-02).md`. Item separado, não é bug: modelo/interações são client-side (2º player precisa do mod + estilo ligado).

## v3.1.0 — 01/12/2026 (KATIE) — LOTE DE REFINO (F2.2 + F2.1 + F1 + F2-tlc)

- **Natureza**: 4 features do Plano Refino V3, todas com API **verificada em bytecode 26.3** (javap do `minecraft-common-deobf-26.3.jar`), build verde, jar verificado classe a classe.
- **Jar**: `Downloads\trident mod\chamado-do-mar\build\libs\chamado_do_mar-3.1.0.jar` — 202.109 bytes, sha256 `5657e1d77aef181c477135289a6b3081722f35524ecc79ebf4654f1e189b33d7`.
- **Repo git novo** no projeto (`chamado-do-mar/`): baseline `49de11a`, commits `c79d0f7` (F2.2), `30ca20b` (F2.1), `cce5590` (F1), `3c8094c` (F2-tlc), + packaging.
- **Backup baseline v3.0.1** (jar + src tarball): `Downloads\trident mod\backups\v3.0.1-baseline-2026-12-01\`.
- **F2.2 — Raio de combate player-safe** (toggle `lightningPlayerSafe`, default ON):
  - Mata o bug conhecido do v3.0.0: "raio de combate acerta o próprio jogador quando o mob está perto".
  - Novo `ChannelingHelper.strikeEntity()`: bolt `visualOnly` (verificado: `LightningBolt.tick` pula o scan de área inteiro com `visualOnly=true`) + `Entity#thunderHit` **direcionado na vítima** (5.0F + fogo 8s — valores do bytecode; mantém reação vanilla: porco→zumbi etc.).
  - Aplica no Channeling all-weather (mixin ~439) e no raio do sentinela (mixin ~454); OFF = comportamento clássico (área).
- **F2.1 — Trilha de recall refina p/ tema Poseidon** (toggles existentes, default ON):
  - `energyTrail`: ELECTRIC_SPARK ×2 + BUBBLE_POP (quintessence) a cada 3 ticks; a cada 6: END_ROD + SPLASH ×2 (cobalto) + BUBBLE.
  - `microArcs`: arcos bitema **cobalto `0xFF2E6FE0` / quintessence `0xFFDFF6FF`** (era cyan-claro `0xFF55FFFF`), comprimento 8→12.
  - Partículas server-side (`sendParticles`) → aparece nos 2 clientes em multiplayer.
- **F1 — Modo sólido** (toggle `tridentSolidMode`, default OFF):
  - Novo `AbstractArrowMixin` (mixin em `AbstractArrow#onHitBlock` HEAD, cancellable; em 26.3 o tridente não tem `onHitBlock` próprio — `ThrownTrident` herda de `AbstractArrow`):
    - Bloco quebrável: `level.destroyBlock(pos, true, trident, 0)` (4-args em 26.3; 4º = 2º flag do `setBlock`, 3=UPDATE_ALL) → drops vanilla + partículas + `GameEvent.BLOCK_DESTROY` (tudo dentro do destroyBlock) e o tridente **segue voando** (perfura em cadeia).
    - Indestrutível (`getDestroySpeed < 0`: bedrock etc.): intacto e o tridente **atravessa** (avanço de posição 1 bloco além da face — mesma técnica do vanilla `setPos` no `onHitBlock`).
    - Guard: tridente lento (`lengthSqr() < 0.05`) = comportamento normal (não escava chão parado).
- **F2-tlc — TLC cross-dim sem leak**:
  - O ticket já era colocado no level do próprio tridente (correto por design), mas não rastreava dimensão: ao cruzar dim (recall cross-dim, teleporte, portal) o ticket antigo vazava na dimensão antiga para sempre.
  - Agora: campo `ml$ticketDim` (`ResourceKey<Level>` — modelo novo do 26.3: `Level#dimension()`); ao detectar mudança de dim, remove o ticket **no level antigo** via `server.getLevel(key)`.
- **APIs 26.3 novas aprendidas (bytecode)**: dano de raio mora em `Entity#thunderHit` (o `LightningBolt` não chama `hurt`); `ThrownTrident` → pacote `projectile.arrow`, estende `AbstractArrow`; `Vec3.lengthSqr()` (era `lengthSquared`); `BuiltInRegistries.BLOCK` = `DefaultedRegistry<Block>`; dimensões = `ResourceKey<Level>` (`Level.OVERWORLD/NETHER/END`).
- **Packaging**: descrição no `fabric.mod.json` + README atualizados p/ as 4 features.
- **Instalado 01/12 17:49** no perfil `Fabric 26.3 (1) (1)` (jogo fechado; hash build↔perfil idêntico `5657e1d7…`; jar antigo arquivado em `backups\v3.0.1-baseline-2026-12-01\perfil-antes-da-troca\`). **Validado in-game 01/12 (Paulo): "funcionando perfeitamente"** — os 4 itens do lote. Restante: trilha Poseidon em **multiplayer c/ o amigo** (os 2 clientes veem — item da fase 3 do plano).
- **Backup v3.1.0 (01/12 19:47):** jar + src tarball + sha256 em `Downloads\trident mod\backups\v3.1.0-2026-12-01\`; **jar arquivado no cofre (Obsidian)**: `cofre pj\Projetos\Manual Loyalty\artefatos\chamado_do_mar-3.1.0.jar` (hash idêntico).
- **Decisão (Paulo, 01/12):** **Stormbreaker ESTACIONADO** — "vou deixar de lado ele tá dando muito trabalho" → z-fighting cabeça-cabo e refinamentos do machado saem do P1; produção P1 segue só com display do arremesso + emissive no thrown.
- **Lab headless** (`Documents\test-lab-mine`) **não existe mais** (limpeza anterior) — validação do F2-tlc fica no teste in-game acima; rebuild do lab é trabalho separado.

## v3.0.1 — 11/30/2026 (KATIE) — CORREÇÃO: mod "quebrou total" (nada funcionava)

- **Sintoma**: game sobe, mod aparece carregado, menu abre — mas ZERO funcionalidade de tridente (recall, sentinela, chunk loading, raio, teleporte).
- **Causa raiz (verificada em bytecode + logs)**: no v3.0.0 o `ThrownTridentMixin` foi refeito com `extends ThrownTrident` (item 3 da lista de correções de compilação do v3.0.0 — esse era o tiro no pé). Com `extends`, a validação do Mixin em runtime falha (`InvalidMixinException: Super class ... not found in the hierarchy of target class` no `Knot.init`) → o mixin central do tridente não aplica → todo o core morre em silêncio.
- **A arapuca completa**: o jar v2.0.2 (que FUNCIONAVA no 26.3, `fabric.mod.json` = `~26.3`) tem o mixin SEM extends (`implements ManualLoyaltyTrident` só) e com casts por bridge: `ThrownTrident self = (ThrownTrident)(Object)this;`. O bytecode apaga o cast `(Object)` (no-op) e o Vineflower, ao descompilar, "simplifica" para `(ThrownTrident)this` — que **não recompila** em Java (cast entre classes sem relação é ilegal, testado em JDK 25). Ou seja: fonte descompilada → erro de cast → "correção" com `extends` → compila, mas quebra em runtime.
- **Mudança (cirúrgica, espelha o jar v2.0.2 que funciona)**:
  1. `ThrownTridentMixin`: removido `extends ThrownTrident` e o construtor → `implements ChamadoDoMarTrident` somente (igual ao v2.0.2).
  2. 23 casts restaurados com bridge: `(ThrownTrident)this` → `(ThrownTrident)(Object)this` (15) e `(Entity)this` → `(Entity)(Object)this` (8).
  3. Nada mais tocado (demais mixins já eram idênticos ao v2.0.2 em estrutura — comparados um a um via javap).
- **Verificado**: build OK; javap do jar novo = espelho do jar v2.0.2 (`implements` only); jar trocado no perfil `Fabric 26.3 (1)` (jar quebrado arquivado em `retirado-do-perfil\broken-3.0.0\`).
- **RESOLVIDO (01/12/2026 14:30 BRT)**: teste in-game do Paulo em perfil dedicado — perfil Modrinth App **"Fabric 26.3 (1) (1)"**, world "teste mod chamado do mar". Confirmação dele: "tudo funcionando perfeitamente". Verificado por KATIE no `latest.log` (01/12 14:28): mod na lista de loading, "Chamado do Mar inicializado", "client pronto — teclas: recall=R menu=U raio=F8 teleporte=F9" (keybinds registrados com os defaults), **zero `[ERROR]`, zero `InvalidMixinException`**.
- **Lição (pré-regra p/ mixin em decompilado)**: cast em mixin sem `extends` SEMPRE passa por `(Object)` na fonte; descompilador remove o bridge. Ao re-empacotar código decompilado, diffar a declaração da classe (super_class) contra o jar de origem via javap.

## v3.0.0-r2 — 11/30/2026 (GLM 5.3 Flash, auditado por KATIE)

- **Natureza**: correção de bug visual — "dois tridentes na mão" (haste magenta brilhante).
- **Causa raiz** (verificada por KATIE no JSON do pack): o resource pack *Enchantment Glows v1.12.1* (perfil Fabric 26.3 (1)) sobrescreve `minecraft:items/trident.json` com composite (tridente 3D `special`, base `minecraft:item/trident_in_hand` + casca de glint `enchanted_trident_in_hand_thin_extra`). O mod sequestrava essa base com o modelo custom → transforms divergiam → dois tridentes.
- **Mudança**: removidos `assets/minecraft/models/item/trident_in_hand.json` e `trident_throwing.json` do mod. O `items/trident.json` do mod (select model) **continua intacto**.
- **Jar**: rebuild 16:43 (mesma versão 3.0.0).
- **Verificado por KATIE**: arquivos removidos no src e ausentes do jar novo; pack confirmado nos resourcepacks do perfil; **perfil ainda roda o jar antigo `manual-loyalty-2.0.2.jar`** (novembro/out 10) — o novo não está instalado em `mods/`.
- **Tradeoff restante (a GLM não citou)**: com Enchantment Glows ativo, o `trident.json` do pack tem precedência TOTAL sobre o do mod → tridente aparece com a cara do pack (3D vanilla + glint se encantado) e as skins custom (Poseidon/Mjolnir/Stormbreaker) ficam ocultas. Skins custom só aparecem com o pack desligado (ou em worlds sem ele).
- **Pendente (RESOLVIDO 30/11 ~18:30)**: troca dos jars na pasta `mods/` do perfil executada por KATIE — `manual-loyalty-2.0.2.jar` removido (arquivado em `Downloads\trident mod\retirado-do-perfil\`) e `chamado_do_mar-3.0.0.jar` copiado (198742 bytes, byte-exato).

## v3.0.0 — 11/30/2026 (KATIE)

- **Natureza**: recompile do v2.0.2 (base 25.1) para **26.3 / Fabric Loader 0.19.3 / JDK 25**. **ZERO mudança funcional.**
- Novo modid: `chamado_do_mar` (era `manual_loyalty`). Comando: `/cmdm`.
- **Jar**: `Downloads\trident mod\chamado-do-mar\build\libs\chamado_do_mar-3.0.0.jar` (~199KB, 31 classes, verificado: classes + assets + mixin + manifest).
- **Correções de compilação** (apenas dano de decompilação, nenhuma mudança de lógica):
  1. `CommandSource` → `net.minecraft.server.command.CommandSource` (23 refs)
  2. Mixins: nomes de parâmetros restaurados do bytecode 25.1; `Level`→`ServerLevel`; `LevelHeightLimit`→`WorldDimensions`; `BlockState.getMaterial`→`hasTag(Blocks.BEDROCK)`
  3. `ThrownTridentMixin`: construtor explícito `super(type, level)` + import `net.minecraft.world.level.Level`
  4. `ChamadoDoMarConfigScreen` (YACL): 16 builders perderam inference de genéricos → type witnesses `Option.<Integer>createBuilder()` etc.
- **Bugs conhecidos** (handoff agente de visão — GLM 5.3):
  - `LoyalTridentRenderer` (client/render) é código decompilado, nunca validado visualmente — 14 métodos de render. Visual dos 3 modelos, in-hand, throwing e cena de recall pode estar quebrado.
  - `recallLightning` (raio vanilla no recall) spama muito — virará rastro de energia (fase v3.1).
  - Raio de combate acerta o próprio jogador quando o mob está perto.
- **O que continua idêntico ao v2**: 3 skins (Poseidon/Voltron, Mjolnir, Stormbreaker), channeling em qualquer clima, chunk loading, riptide com balde, raio sob comando, sentinela de combate, teleporte ao tridente, menu `/cmdm` completo.
- **Backup**: `cofre pj\Backups\Chamado do Mar v3.0.0 - backup seguranca 2026-11-30.zip` (fontes + libs + jars + docs).

## v2.0.2 — base original (25.1)

- Jar: `Downloads\trident mod\manual-loyalty-2.0.2.jar` (nome antigo: *Manual Loyalty*).
- Decompilado (Vineflower + CFR) em `Downloads\trident mod\decompiled\` — base da recompile v3.0.0.
- Features: 3 modelos de tridente, channeling universal, chunk loading, riptide c/ balde, raio sob comando, sentinela, teleporte, menu YACL.
