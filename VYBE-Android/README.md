# VYBE Player para Android

Versão Android do VYBE Player: **toca músicas, organiza playlists e baixa do YouTube direto no celular**.

- Interface: Kotlin + Jetpack Compose (abas Player, Baixar e Config)
- Áudio: Media3 / ExoPlayer, com notificação e tocando em segundo plano
- Downloads: yt-dlp + ffmpeg embutidos (biblioteca youtubedl-android), em serviço de primeiro plano
- As subpastas de `Music/VYBE` viram playlists, como no programa do computador

## Como gerar o APK (sem instalar nada no computador)

1. Crie uma conta e um repositório novo no GitHub (pode ser privado).
2. Envie **todos** os arquivos desta pasta, incluindo a pasta oculta `.github`.
   Se o envio por arrastar não levar a `.github`, use *Add file > Create new file*, digite
   `.github/workflows/build.yml` e cole o conteúdo do arquivo que está nesse caminho.
3. Abra a aba **Actions** do repositório. O build roda sozinho a cada envio (ou clique em *Run workflow*).
4. Quando terminar (uns 5 a 10 minutos), abra a execução e baixe o arquivo **VYBE-Player-APK** em *Artifacts*.
   Descompacte o zip: dentro está o `.apk`.
5. Passe o `.apk` para o celular e instale. O Android vai pedir para permitir instalar de "fontes desconhecidas".

Se o build falhar, abra a execução em Actions, copie o erro vermelho e me envie.

## Onde ficam os arquivos

Tudo vai para **Downloads/VYBE MUSICS**: as músicas em `MP3` e os vídeos em `MP4`; cada playlist vira uma subpasta.
Para isso o app pede "Acesso a todos os arquivos" (Android 11+) na primeira abertura, ou em Config > Armazenamento.
Sem a permissão ele usa a pasta interna do app e, ao liberar depois, move tudo para Downloads/VYBE MUSICS.

## Usando

- **Player:** músicas por playlist (chips no topo). ⋮ ao lado de cada música: tocar em seguida, adicionar à fila,
  mover para cima/baixo e apagar. ⋮ da playlist: ordenar, inverter, renomear e apagar. Toque no player de baixo
  para abrir a tela cheia, onde também está o **volume de 0 a 200%** (acima de 100% amplifica além do celular).
- **Vídeos:** os MP4 baixados ficam nesta aba, separados da música. Cada vídeo tem ⋮ com mover para cima/baixo,
  e apagar; a playlist tem ordenação, inverter e apagar. Toque para assistir.
- **Baixar:** digite o nome ou cole um link e toque na lupa. O app mostra **capa, nome e músicas** para conferir.
  Escolha **MP3** (48 a 320 kbps) ou **MP4** (144p a 1080p ou Máximo). Em playlists há o botão
  "Acompanhar esta playlist" para baixar sempre as novidades.
- **Config:**
  - *Papel de parede:* capa da música, **fotos** ou **vídeos** (ao marcar abre a galeria/Google Fotos) ou
    **sem fundo** (padrão ou uma cor escolhida na paleta, por nome, #HEX ou R,G,B).
  - *Cores* (toque na engrenagem ⚙ ao lado de cada item para abrir a paleta): textos verdes, textos pretos, textos do cmd (área de instalação) e **opacidade do fundo** dos painéis
    (0% deixa só as letras sobre o papel de parede).
  - *Reprodução:* voltar na mesma música e no mesmo momento, e volume até 200%.
  - *Playlists que se atualizam sozinhas:* cole links; o app confere ao abrir e a cada 6 horas (só no Wi-Fi, se
    marcado) e baixa só o que é novo. Na primeira vez baixa a playlist toda.
  - Formatos de áudio, cookies.txt e atualização do yt-dlp.

## Se o YouTube bloquear

O erro "Sign in to confirm you're not a bot" também pode aparecer no celular. Exporte um `cookies.txt` do YouTube
no navegador do computador e importe em Config > Importar cookies.txt. Se os downloads pararem de funcionar de uma
hora para outra, use Config > Atualizar yt-dlp.

## Limitações desta primeira versão

- Não foi compilado nem testado no aparelho antes da entrega: podem aparecer erros de build ou ajustes de interface.
- Sem Spotify (só YouTube). A sincronização automática em segundo plano depende do Android deixar o app rodar (economia de bateria pode atrasar).
- Só toca músicas baixadas pelo próprio app.
- O APK gerado é de depuração (assinado com a chave de debug), próprio para uso pessoal e para o curso.
- A biblioteca youtubedl-android é GPL-3.0, então este app também deve seguir a GPL-3.0 se for distribuído.
- Lojas como a Google Play proíbem apps que baixam do YouTube: instale o APK direto no celular.
