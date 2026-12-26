# Animações — Parte 06: Habilidades especiais

> Estado: planejada. Pode ser dividida em subpartes independentes; cada uma exige revisão própria.

## Ordem sugerida

1. **Riptide**: preparação, impulso, rotação/pose durante deslocamento e saída; distinguir Riptide vanilla do voo de Loyalty.
2. **Channeling**: antecipação curta, resposta visual no impacto do raio e recuperação; só quando Channeling realmente dispara.
3. **Raio sob comando**: gesto de comando e feedback de cada ativação; segurar tecla não deve gerar animação de ataque por frame.
4. **Sentinela/combate automático**: postura de espera, aquisição de alvo, ataque, retorno à âncora; sincronizar com os estados reais do manager.
5. **Teleporte/recall interdimensional**: efeito de partida/chegada, sem desenhar um percurso físico falso entre dimensões.
6. **Balde/Riptide e interações**: gesto específico apenas se a ação correspondente for aceita.

## Requisitos comuns

- Cada habilidade precisa de uma máquina de estados própria e não pode reutilizar a flag de auto-spin como identificador universal.
- Gatilhos devem vir do servidor ou do resultado autoritativo da ação.
- Desativar a feature na config deve suprimir apenas a animação associada, não quebrar a mecânica.
- Sem bloquear controles, mão/slot, inventário ou câmera.
- Configurações de partículas/som/animação devem ter defaults moderados e respeitar client/server.

## Critérios de aceitação

- Riptide e voo Loyalty nunca se confundem visualmente.
- Channeling só anima quando raio válido foi criado.
- Raio sob comando não repete pose a cada tick de hold.
- Sentinela não anima ataque enquanto apenas procura/alinha alvo.
- Teleporte cross-dimension não cria trail atravessando dimensões.
- Testes individuais e LAN para cada habilidade ativada.

## Revisão

Cada subparte deve ser aprovada isoladamente. Não agrupar várias habilidades num único commit grande.
