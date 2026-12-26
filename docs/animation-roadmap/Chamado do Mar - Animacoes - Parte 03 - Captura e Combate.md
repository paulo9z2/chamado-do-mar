# Animações — Parte 03: Retorno e captura

> Estado: planejada. Depende da Parte 02.

## Objetivo

Fazer a volta do tridente ser tão clara quanto o lançamento, incluindo a transição de projétil para item na mão do dono.

## Escopo

- Estado visual de retorno ativado apenas quando a lógica existente de Loyalty/recall realmente inicia o retorno.
- Orientação do tridente apontada para o dono/destino, interpolada sem alterar a velocidade ou a curva de retorno.
- Trail diferente do voo de ida, porém coerente com a identidade visual do mod.
- Animação de antecipação do jogador ao perceber o retorno, se houver espaço sem bloquear controles.
- Captura: mão/braço acompanha o item chegando; transição limpa de entidade projetil para ItemStack na mão.
- Casos de retorno entre dimensões e recall manual devem usar estados próprios, sem fingir que o tridente percorreu o espaço quando foi teletransportado.
- Se inventário estiver cheio ou o tridente não puder retornar, respeitar o comportamento atual e cancelar efeitos de captura.

## Máquina de estados proposta

`OUTBOUND -> RETURN_START -> RETURNING -> CATCH -> IDLE`.

Alternativas terminais: `RETURN_CANCELLED`, `RETURN_TELEPORTED`, `RETURN_DROPPED`, `OWNER_UNAVAILABLE`.

## Inspeção técnica necessária

- Mapear `TridentRecallHelper`, mixins de Loyalty, `LoyalTridentRenderer` e condições de pickup.
- Identificar no servidor o instante real em que `dealtDamage`, `inGround`, pickup e remoção mudam.
- Distinguir retorno vanilla, recall manual, retorno interdimensional e captura normal.
- Projetar payloads/eventos mínimos: início, tipo de retorno e captura; nunca enviar posição por tick se a entidade já sincroniza.
- Garantir limpeza se o dono morrer, desconectar, trocar dimensão ou se o projétil for removido.

## Critérios de aceitação

- O efeito de retorno só aparece quando o tridente está efetivamente retornando.
- O visual segue o movimento real; não teleporta o modelo nem interfere na física.
- A captura coincide com o item aparecer na mão/inventário.
- Observadores LAN veem o retorno e captura, mesmo sem pressionar teclas.
- Recall instantâneo/interdimensional não produz trilha falsa atravessando dimensões.
- Sem duplicar item, perder tridente ou alterar pickup/inventário.
- Testes para Loyalty vanilla, recall manual, recall entre dimensões e inventário cheio.

## Revisão obrigatória

Registrar cada caminho de retorno em vídeo/log, confirmar ausência de duplicação/perda e aprovar antes da Parte 04.
