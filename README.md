# jsn-Menu

タイトル画面に **「サーバーに参加」ボタン** を足すMOD（Minecraft 1.21.1 / NeoForge）。
押すだけで決めたサーバーに入れます。MODパックを配るときに便利です。

**遊ぶ人のパソコン（クライアント）の `mods` フォルダに入れてください。** サーバーには入れなくても大丈夫です（入れても問題ありません）。

## 設定
一度起動すると `config/jsn_menu-client.toml` ができるので、`serverAddress` にアドレスを書いてください。

```toml
serverAddress = "play.example.com"
serverName = "jsnサーバー"
buttonText = "サーバーに参加"
addToServerList = true
hideSingleplayer = true
hideMultiplayer = true
hideRealms = true
hideMods = false
```

- `serverAddress` が空のときは、ボタンは出ません
- `addToServerList = true` だと、マルチプレイのサーバー一覧にも自動で入ります
- `hide○○ = true` のボタンは隠れて押せなくなります（残ったボタンは上に詰めて並びます）

## Prism Launcher でMODパックを配るとき
インスタンスの `minecraft/config/jsn_menu-client.toml` にアドレスを書いてから書き出せば、受け取った人の画面にもボタンが出ます。
