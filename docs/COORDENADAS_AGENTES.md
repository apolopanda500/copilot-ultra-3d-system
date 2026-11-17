# 🤝 Coordenadas entre os 2 Agentes — Copilot Ultra 3D System

Regras para evitar conflito de arquivos. Complementa o `ESTADO_ATUAL_PROJETO.md`.

## Divisão de ownership

| Área | Dono | Arquivos |
|---|---|---|
| Engenharia, CI, testes, release | Agente A (build/testes) | `.github/workflows/*`, `scripts/*`, build gradle, tag/release |
| Produto, UI, textos, redesign | Agente B (agente paralelo) | `MainActivity.kt`, `*Activity.kt`, `ui/design/*`, `CopilotDesignSystem.kt` |
| Motor de gênero | Compartilhado — coordenar | `GenderSystemReal.kt`, `NextGenSilhouetteRenderer.kt` |
| Docs | Ambos, um por vez | `docs/*` |

## Regras
1. Antes de editar um arquivo do outro, olhar o `git diff` — se houver mudança não commitada do parceiro, não sobrescrever: adaptar por cima (como aconteceu com os gestos no `OnboardingWizardActivity.kt`, que ficaram intactos).
2. Commits pequenos e com escopo claro; `git add` só do que cada um tocou (evitar `git add -A` cego).
3. Build compartilhado: **uma** `.\gradlew.bat assembleRelease` por rodada; quem roda avisa; quem termina instala com `adb -s R9XY1016R6V install -r`.
4. Release (tag `v*`) só com o app validado no aparelho físico e os dois builds verdes no CI.
5. Se dois agentes precisarem do mesmo arquivo ao mesmo tempo, dividir por seções e avisar no commit (`chore: coordenação A/B`).

## Estado nesta rodada (17/11)
- Gênero real (GenderSystemReal): OK — trocando Masculino ⇄ Feminino no aparelho.
- Onboarding: redesign premium do Agente B + correção factual dos gestos (2 toques = mic, 3 toques = acrobacia, rosto espiando = volta) pelo Agente A.
- Build conjunto pendente: `assembleRelease` → instalar → verificar 4 abas → commit coordenado → push.
