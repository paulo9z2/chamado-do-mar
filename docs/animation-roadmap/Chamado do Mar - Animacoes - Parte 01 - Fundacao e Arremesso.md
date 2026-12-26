# Animações — Parte 01: Fundação e Arremesso

> Estado: planejada. Não iniciar antes da Parte 00 ser aprovada.

## Objetivo

Criar uma animação de preparação e uma animação legível de arremesso do tridente, tanto em primeira quanto em terceira pessoa, sem depender de `isUsingItem` global nem modificar o comportamento vanilla de arremessos rápidos.

## Escopo

- Preparação/wind-up: mão leva o tridente para posição de arremesso, corpo antecipa o movimento e retorna à pose neutra se cancelar.
- Liberação: transição curta e clara entre preparação e lançamento, com extensão do braço, rotação do tronco e follow-through.
- Primeira pessoa: braços/item devem acompanhar a mesma fase, sem duplicar o tridente nem deslocar HUD/mira.
- Terceira pessoa: animação visível para o próprio jogador e para observadores LAN.
- Mão principal/secundária e braço direito/esquerdo.
- Compatibilidade com keybind remapeada e carga por botão direito.

## Fora de escopo

- Mudar força, spread, cooldown, dano ou tempo de carga.
- Alterar a trajetória do projétil.
- Criar ainda a animação de voo/retorno (Partes 02 e 03).

## Máquina de estados proposta

`IDLE -> WINDUP -> RELEASE -> RECOVERY -> IDLE`

Cancelamentos: troca de item/mão, soltar a tecla de carga, abrir GUI quando aplicável, morte, desconexão, receber dano/interrupção se a mecânica atual cancelar, ou perder a condição de arremesso. O estado deve ser limpo em todos os caminhos.

## Inspeção técnica necessária

- Mapear `ChargedThrowManager`, payloads e `ChamadoDoMarClient`.
- Identificar pontos reais de extração de estado do Avatar e render de primeira pessoa na 26.3.
- Confirmar como sincronizar início e fim sem enviar pacotes por frame.
- Determinar se keyframes simples cabem em `ModelPart` procedural ou se GeckoLib oferece integração segura para braços/itens sem substituir o renderer do Avatar.
- Auditar mixins já existentes para não duplicar `isUsingItem`/`THROW_TRIDENT`.

## Entregáveis

1. Documento com timeline de cada fase em ticks e curvas de easing.
2. Implementação de estados de animação com fallback vanilla.
3. Pose terceira pessoa.
4. Pose primeira pessoa.
5. Sincronização de eventos para observadores LAN.
6. Testes de cancelamento, troca de mão e keybind.

## Critérios de aceitação

- Arremesso rápido sem carga permanece visual e funcionalmente vanilla, a menos que o jogador escolha explicitamente animação para ele.
- Wind-up acompanha a duração real da carga; não congela braço após cancelamento.
- A liberação coincide com o momento real em que o servidor aceita o arremesso.
- Jogador remoto vê a mesma sequência, com tolerância de interpolação, sem depender de pressionar sua própria tecla.
- Primeira e terceira pessoa não exibem braços/item duplicados ou pose presa.
- Sem alteração na velocidade, direção, dano, Loyalty ou consumo do item.
- `gradle build`, `runClient`, mundo local e teste LAN aprovados.

## Revisão obrigatória

Registrar vídeo/prints ou observações reproduzíveis, logs, hashes do build e resultado de cada critério. Não iniciar a Parte 02 até aprovação.
