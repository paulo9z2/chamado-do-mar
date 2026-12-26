# Animações — Parte 02: Voo de ida e acompanhamento

> Estado: planejada. Depende da Parte 00 e da Parte 01.

## Objetivo

Dar vida ao tridente após sair da mão e ao jogador enquanto acompanha o projétil com G pressionada. Distinguir visualmente a animação do projétil da pose do jogador.

## Escopo A — tridente em voo

- Transição clara mão -> projétil no frame/tick de lançamento.
- Orientação do modelo alinhada ao vetor de velocidade, com suavização para evitar tremor.
- Rotação axial/spin ajustável por estilo de tridente.
- Trail/esteira opcional e discreta, com limites de partículas e sem custo excessivo.
- Variação visual de aceleração/velocidade sem mudar a física real.
- Preservar renderer e modelos existentes: Percy, Mjolnir, Stormbreaker e modelo Loyalty customizado.

## Escopo B — jogador acompanhando o tridente

- Substituir a pose genérica de auto-spin por animação de voo intencional: entrada, cruzeiro, correção de direção, desaceleração e saída.
- Pose legível de corpo inteiro; braços/pernas não devem parecer congelados.
- Movimento visual secundário sutil (roupa/capa apenas se houver caminho seguro).
- A animação ativa somente enquanto a sessão de voo está ativa; G continua controlando gameplay no servidor.
- Ao soltar G, parar acompanhamento imediatamente e transicionar a pose para queda/aterrissagem, sem manter spin vanilla.

## Máquina de estados proposta

`PROJECTILE_LAUNCH -> PROJECTILE_CRUISE -> PROJECTILE_HIT_OR_RETURN`

Jogador: `FLIGHT_ENTER -> FLIGHT_CRUISE -> FLIGHT_BRAKE/RELEASE -> FALL_OR_LAND`.

## Inspeção técnica necessária

- Verificar se `AvatarRenderState` é atualizado para todos os clientes e como a flag de auto-spin chega ao observador.
- Separar `trident flight session` de `auto-spin vanilla`; não usar uma flag genérica se ela puder ser acionada por Riptide.
- Estudar `LoyalTridentRenderer` e `ThrownTrident` para alinhar modelo ao movimento sem sobrescrever orientação física.
- Avaliar GeckoLib para o modelo do projétil (entidade substituída) versus animação procedural no renderer atual.
- Confirmar que `G` não é necessário no cliente observador; o estado do servidor deve replicar a animação.

## Critérios de aceitação

- O tridente mostra rotação/pose coerente com a direção real, sem mudar trajetória ou hitbox.
- A animação do jogador é visivelmente diferente da pose vanilla de Riptide/auto-spin.
- Jogador A segura G e jogador B vê o mesmo voo em LAN.
- Soltar G encerra o follow no servidor e a pose entra na saída sem ficar presa.
- Colisão, recall, timeout, remoção, troca de dimensão e desconexão limpam animações.
- Outros jogadores usando Riptide não recebem a pose customizada do voo de Loyalty.
- Performance estável com múltiplos tridentes; sem partículas ilimitadas.

## Revisão obrigatória

Comparar vídeo de ida com/sem animação; verificar primeira/terceira pessoa e observador LAN. Só iniciar Parte 03 após todos os critérios passarem.
