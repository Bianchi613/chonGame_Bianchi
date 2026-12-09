# Moon Patrol

Jogo arcade de patrulha lunar feito em JavaFX. A missão é enfrentar ondas de naves inimigas, sobreviver a dez fases e derrotar o chefão final.

## Executar

Requisitos: JDK 11 ou superior e Maven.

```powershell
cd game
mvn clean javafx:run
```

Também é possível executar a classe `chon.group.Engine` pela IDE com as dependências JavaFX do `game/pom.xml`.

## Controles

| Tela | Tecla ou ação | Resultado |
| --- | --- | --- |
| Abertura | `C`, `1` ou `1` do teclado numérico | Insere um crédito, até o máximo de 9 |
| Abertura | `Enter` ou `Espaço` | Inicia uma partida e gasta um crédito |
| Abertura | Clique | Insere o primeiro crédito; com crédito disponível, inicia a partida |
| Partida | Setas | Move a nave |
| Partida | `Z` | Atira |
| Partida | `P` | Pausa ou retoma |
| CONTINUE | `C`, `1` ou `1` do teclado numérico | Insere crédito durante a contagem |
| CONTINUE | `Enter` ou `Espaço` | Gasta um crédito e retoma a fase atual |

A partida começa com três vidas. Ao perder todas, a tela de CONTINUE conta de **9 até 0**. Continuar restaura as três vidas e mantém a fase e a pontuação. Se o tempo acabar, o jogo volta à abertura.

## Abertura e recordes

Sem iniciar uma partida, a abertura repete: **história → logo → demonstração automática → recordes**. A tela de recordes aparece apenas quando há pontuações salvas. A demonstração não gasta créditos nem altera a partida.

Destruir naves rende pontos. Após vencer o chefão, o jogador informa o nome para salvar o resultado. Os cinco maiores resultados aparecem na abertura. Os recordes são gravados em `~/.moon-patrol/records.tsv` (na pasta do usuário).

## Origem

O projeto começou a partir do [Chon Game](https://github.com/profpantoja/chonGame), material das disciplinas Linguagens e Técnicas de Programação II e Introdução à Orientação a Objetos. A [wiki do curso](https://github.com/profpantoja/chonGame/wiki) reúne a documentação original.
