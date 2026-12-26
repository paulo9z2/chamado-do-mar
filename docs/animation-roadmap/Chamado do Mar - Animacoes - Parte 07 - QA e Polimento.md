# Animações — Parte 07: QA, polimento e release

> Estado: planejada. Bloqueadora antes de declarar o pacote de animações concluído.

## Matriz de compatibilidade

- Renderers: skin padrão/slim, armadura em todas as peças, capa, elytra, itens nas duas mãos, invisibilidade, espectador e nameplate.
- Entidades: múltiplos tridentes simultâneos, projétil de outro jogador, Loyalty parado, retorno, sentinela e entidades removidas.
- Contextos: primeira pessoa, terceira pessoa própria, câmera de outro jogador, multiplayer LAN, singleplayer, servidor integrado.
- Mods: GeckoLib presente/ausente conforme dependência declarada; YACL presente/ausente; renderers de terceiros quando disponíveis.
- Config: cada animação ligada/desligada, partículas reduzidas/desligadas, keybind remapeada.

## Performance e robustez

- Medir custo de `setupAnim`, renderer e partículas com 1/5/20 tridentes.
- Evitar alocação por frame, busca global de entidades e envio de payload por tick.
- Limitar partículas por entidade e distância de render.
- Garantir limpeza de estado em unload, disconnect, morte, dimensão, pickup e timeout.
- Se um estado sincronizado faltar, voltar à pose vanilla sem crash.

## Critérios finais

- `gradle build` limpo e `runClient` chega ao menu e entra/sai de mundo.
- Zero `InvalidInjectionException`, `IllegalClassLoadError` ou erros de render relacionados às animações.
- Singleplayer e LAN aprovados com dois clientes.
- Nenhuma regressão nas mecânicas do tridente.
- Perfil Modrinth contém o mesmo SHA-256 do JAR produzido.
- Obsidian e histórico refletem exatamente o que foi testado.
- Commit pequeno e explícito após aprovação; preservar quaisquer mudanças preexistentes não relacionadas.

## Revisão final

Produzir checklist assinado com versão, hash, logs, evidências visuais e resultados. Se qualquer item falhar, manter status em desenvolvimento e não declarar release.
