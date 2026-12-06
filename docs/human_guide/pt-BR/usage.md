# Uso

## Estado atual

O app cobre as 12 telas do MVP: Home, detalhe de nutrientes, Metas, adicionar/editar/ver refeição, o seletor de alimentos com quantidade inline e criar/editar alimento. A interface segue o Figma literalmente — Source Serif 4, preto/branco/cinza, cartões de refeição sem cantos arredondados e barra inferior de 64 dp com Home e Metas. Não há barra superior.

## O que funciona hoje

- **Home** — anel de kcal, dois contadores de nutrientes fixados, "clique aqui para ver tudo", o botão de nova refeição e um cartão por refeição agrupado em café da manhã, almoço, janta e outros. Cada cartão mostra a descrição, as kcal e as ações ver/editar/excluir.
- **Nutrientes** — os oito nutrientes com texto consumido/meta e uma faixa colorida; a faixa fica vermelha quando a meta é ultrapassada. A estrela fixa o nutriente nos contadores da Home (no máximo dois). Ao tentar um terceiro, aparece a faixa preta "Só é possível marcar dois nutrientes para serem exibidos nos widgets".
- **Metas** — oito campos numéricos. Vírgula ou ponto são aceitos, campo vazio é salvo como 0 e salvar substitui as metas do dia. Nutriente sem meta aparece como "sem meta".
- **Refeições** — adicionar, editar, ver e excluir. O seletor de tipo abre inline e empurra o formulário para baixo. O seletor de alimentos busca no catálogo, abre um alimento por vez com a quantidade inline e adiciona à refeição. Os totais da refeição mudam junto.
- **Catálogo de alimentos** — criar e editar a partir do seletor: nome, marca, quantidade de referência e unidade, e os oito nutrientes. Nome duplicado avisa, mas ainda pode ser salvo. Na edição existe "arquivar alimento"; arquivar tira o alimento do seletor e as refeições antigas mantêm o snapshot.
- **Offline** — tudo fica no aparelho; o app não declara a permissão `INTERNET`.

## Navegação

- A barra inferior alterna entre Home e Metas em todas as telas.
- "clique aqui para ver tudo" abre o detalhe de nutrientes.
- O cartão da refeição abre ver, editar ou excluir pelos três ícones.
- `voltar` e o botão voltar do sistema saem de um formulário; um formulário alterado pergunta "Descartar alterações?".
- Limitação conhecida: tocar em uma aba da barra inferior com o formulário alterado descarta o rascunho sem perguntar. Saia com `voltar` ou com o botão do sistema para receber a confirmação.

## O que ainda não existe

- Widgets na tela inicial.
- Histórico, gráficos e exportação de dados.
- Sincronização ou conta (por design; o app é somente offline).

## Dados

Refeições, alimentos e metas ficam no Room, no aparelho. Desinstalar o app ou limpar os dados apaga tudo. Não há backup nesta versão.
