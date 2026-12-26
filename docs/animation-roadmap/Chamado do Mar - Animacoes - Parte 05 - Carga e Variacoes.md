# Animações — Parte 05: Carga, wind-up e variações

> Estado: planejada. Depende das Partes 01–04.

## Objetivo

Dar acabamento ao arremesso carregado, diferenciando níveis de carga e preservando o arremesso rápido vanilla.

## Sequências

- Wind-up em primeira e terceira pessoa com progressão visual proporcional ao tempo real de carga.
- Pequenas mudanças de postura em marcos de carga (ex.: início, meio, carga máxima), sem exigir partículas constantes.
- Soltar a tecla/botão dispara a transição de release no mesmo evento de arremesso aceito pelo servidor.
- Cancelamento retorna à pose neutra e limpa HUD/áudio/partículas.
- Variação por mão e por keybind remapeada.
- Variação opcional por estilo de tridente, mantendo uma linguagem comum.

## Requisitos

- Reutilizar os tempos reais de `ChargedThrowManager`; não estimar carga apenas pelo relógio local.
- Eventos discretos para início/cancelamento/liberação; progresso visual pode interpolar localmente entre marcos sincronizados.
- A animação não deve fazer o servidor aceitar arremesso antes/depois do momento original.
- Respeitar opção de desativar arremesso carregado e fallback vanilla.

## Critérios de aceitação

- 10 ticks mínimos e duração máxima continuam iguais à configuração atual.
- HUD, som e pose concordam quanto ao nível de carga.
- Soltar antes do mínimo, trocar item, morrer ou abrir GUI não deixa pose presa.
- Jogador remoto vê preparação e release coerentes.
- Arremesso vanilla sem carga não sofre atraso nem animação de carga.
- Sem alteração de força, spread, dano ou cooldown.

## Revisão

Testar níveis mínimo/intermediário/máximo, cancelamento e keybind remapeada em singleplayer e LAN. Aprovar antes da Parte 06.
