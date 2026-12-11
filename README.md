![KC Overlay](docs/kc-overlay-logo.png)

# KC Overlay

Port do [KC Overlay](https://github.com/jafkc2/KC-Overlay) para **Minecraft Forge 1.8.9**, feito por Dorpew. O mod mostra os stats dos jogadores do Mush dentro do jogo, sem abrir o overlay externo.

A tela traz level, winstreak, WLR, FKDR, KDR, vitórias e derrotas de quem está na sala. Também marca jogadores usando `/nick`, possíveis cheaters, snipers, silenciados e bans.

## Instalação

Use Forge 1.8.9 e coloque `KcOverlay-0.1.0.jar` na pasta `mods`. O jar `-dev.jar` não funciona no jogo e não é gerado no build.

Aperte **L** para abrir. A tecla pode ser alterada em *Opções → Controles → kc overlay*. A lista é sincronizada com a tab do servidor: quando alguém entra ou sai, a tela muda sozinha.

Comandos de apoio:

- `/kcoverlay` abre a tela
- `/kcoverlay refresh` recarrega a tab
- `/kcoverlay <nick>` consulta um jogador

O mod funciona em qualquer servidor multiplayer. No singleplayer ele não abre e avisa no chat. Os stats vêm da API do Mush, então quem nunca jogou lá aparece marcado como `/nick`.

## Telas

- **Principal** — tabela de jogadores com stats.
- **Configurações** — modo de stats (Bedwars, The Bridge, Duels, Skywars), escala e posição da janela, transparência, colunas visíveis e carregamento automático.
- **Ver jogador** — consulta os stats de qualquer jogador pelo nome.
- **Marcar jogadores** — destaca nomes específicos em vermelho.
- **Sobre** — créditos e links.

A janela pode ser movida com o botão direito ou pela barra no topo. Para redimensionar, arraste o canto inferior direito ou use **Ctrl + roda do mouse**.

## Arquivos

A configuração fica em `.minecraft/.kc/overlay/config.json`. Quem usava o projeto anterior mantém as preferências: `kc_overlay_config.json` é importado na primeira execução.

## Build

Requisito: JDK 8, baixado automaticamente pelo toolchain do Gradle.

```sh
./gradlew build
```

O jar final fica em `build/libs/KcOverlay-0.1.0.jar`.

## Créditos

- KC Overlay original e design: [JafKC](https://github.com/jafkc2/KC-Overlay)
- Port para Forge 1.8.9: Dorpew

Dúvidas, sugestões ou bugs: https://discord.gg/SKwZSpPCN5
