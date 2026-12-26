# Animações — Parte 04: Impacto e recuperação

> Estado: planejada. Depende das Partes 02 e 03.

## Objetivo e eventos

Definir resposta visual para colisão em bloco, entidade, tridente parado/ancorado, retorno interrompido e recuperação. A animação deve refletir o resultado real do servidor, não prever colisão que não ocorreu.

## Sequências

- **Impacto em bloco**: desaceleração visual curta, rotação de assentamento e efeito de contato; depois transição para estado parado/ancorado.
- **Impacto em entidade**: pequeno recoil visual do tridente e feedback discreto; não alterar knockback, dano ou invulnerabilidade.
- **Parado/ancorado**: idle sutil, sem rotação excessiva; orientar modelo conforme superfície quando possível.
- **Recall**: transição do idle para retorno, sem reiniciar o lançamento.
- **Interrupção**: desaparecer/travar efeitos ao remover entidade, trocar dimensão, descarregar chunk ou cancelar recall.

## Requisitos técnicos

- Usar callbacks/estado real de `onHitBlock`, `onHitEntity`, `inGround`, pickup e retorno, depois de confirmar os métodos reais em 26.3.
- Não adicionar hooks duplicados em subclasses quando o método estiver declarado em classe-base (lição da correção `ThrownTridentMixin`/`AbstractArrowMixin`).
- Efeitos de partículas com orçamento por entidade e distância; limitar quantidade e duração.
- Som opcional e configurável; nunca tocar som repetidamente por tick.

## Critérios de aceitação

- Cada tipo de impacto tem leitura visual distinta e curta.
- Nenhum falso impacto quando o tridente passa perto de bloco/entidade.
- Sem alteração de colisão, dano, drops, pickup, modo sólido ou sentinela.
- Efeitos são removidos ao descarregar/remover entidade; sem partículas órfãs.
- LAN: todos os clientes veem um único impacto e a mesma transição.
- Testar Loyalty park, sentinela, modo sólido, hit em entidade, bloco protegido e chunk unload.

## Revisão

Revisar vídeo/log de cada tipo de impacto e confirmar que a animação não duplica eventos. Aprovar antes da Parte 05.
