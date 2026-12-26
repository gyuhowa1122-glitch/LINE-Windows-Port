package com.taka4602.line_wnt.ui

/** Japanese strings: Settings. Keyed by the English source string. */
val JaSettings: Map<String, String> = mapOf(
    // Profile card / notifications
    "Not signed in" to "サインインしていません",
    "Notifications" to "通知",
    "Notify on new messages" to "新着メッセージを通知する",
    "The connection stays open either way — this only controls whether messages raise a notification." to
        "接続はどちらの場合も開いたままです——この設定は、メッセージが通知を出すかどうかだけを制御します。",
    "Mute official accounts" to "公式アカウントをミュート",
    "LINE's service accounts and brand bots still arrive in your chats — they just never raise a notification." to
        "LINEのサービスアカウントやブランドのボットはチャットには届きますが、通知は出ません。",

    // User interface / themes
    "User interface" to "ユーザーインターフェース",
    "The old app's look: glass surfaces, its themes and its motion. The appearance settings below apply only in this mode." to
        "旧アプリの見た目です。ガラス表現、旧アプリのテーマとモーションを使います。下の外観設定はこのモードでのみ適用されます。",
    "This app's original look, unchanged. The old app's appearance settings do not apply in this mode." to
        "このアプリ本来の見た目です。旧アプリの外観設定はこのモードでは適用されません。",
    "Theme" to "テーマ",
    "Applies to the Windows interface only." to "Windowsインターフェースにのみ適用されます。",
    "System" to "システム",
    "Light" to "ライト",
    "Dark" to "ダーク",
    "Midnight" to "ミッドナイト",

    // Legacy appearance (ported sections; English keys are equivalents
    // of the old app's Japanese wording)
    "Appearance" to "外観",
    "Dark base color" to "ダークのベースカラー",
    "Green" to "グリーン",
    "Blue" to "ブルー",
    "Turns the parts of the Dark theme that were green blue. The background and the blackish parts do not change (not applied to Midnight). The blue is based on #00345B." to
        "「ダーク」テーマで緑だった部分を青くします。背景や黒っぽい部分は変わりません（Midnightには適用されません）。ブルーは #00345B が基調。",

    // Animation speeds (ported section)
    "Animation speed" to "アニメーション速度",
    "Adjust each kind of speed individually. 1.0× is the factory default, and larger is faster." to
        "各種類の速度を個別に調整します。1.0×が出荷時の標準で、大きいほど速い。",
    "Menu (glass card opened by long-press)" to "メニュー（長押しで開くガラスカード）",
    "Screen transitions (list, chats, profile)" to "画面遷移（リスト・会話・プロフィール）",
    "Photo & video viewer" to "写真・動画ビューアー",
    "Other fades, appearances and disappearances" to "その他のフェード・表示・消去",

    // Glass rendering (ported section; level wording is GlassLevel's own)
    "Glass rendering" to "ガラスの描画",
    "The amount of glass effect (blur, refraction and brightness tracking) applied to the UI. Lighter settings save power and feel snappier, but show less visual information. Pick what suits your device." to
        "UIのガラス表現(ぼかし・屈折・明るさ追従)の量。軽くするほど省電力・軽快になりますが、見た目の情報が減ります。端末の軽さに合わせて選んでください。",
    "Highest" to "最高",
    "High" to "高",
    "Medium" to "中",
    "Low" to "低",
    "Lowest" to "最低",
    "Enables everything: backdrop sampling, blur, refraction, chromatic aberration and brightness tracking. The prettiest setting, and the heaviest." to
        "背景サンプリング・ぼかし・屈折・色収差・明るさ追従をすべて有効にします。最も綺麗で、最も重い設定です。",
    "Stops backdrop brightness tracking. Blur and refraction stay, so it looks almost identical, but the per-frame backdrop read-back stops." to
        "背景の明るさ追従を止めます。ぼかしや屈折は残るので見た目はほぼ同じですが、毎フレームの背景読み戻しが止まります。",
    "Stops the gloss and chromatic aberration, and thins the blur. The refracted glass texture stays, but the edge highlight is gone." to
        "光沢と色収差を止め、ぼかしを薄めます。屈折によるガラスの質感は残りますが、縁のハイライトが消えます。",
    "Keeps the refracted glass texture while minimising the blur to get lighter still. Gloss and brightness tracking are off. A genuine glass look, with no roughness." to
        "屈折によるガラスの質感を保ったまま、ぼかしを最小限にしてさらに軽くします。光沢・明るさ追従は停止。粗さのない本物のガラス風の見た目です。",
    "Stops sampling the backdrop altogether and substitutes a plain translucent surface. The lightest of all, but with no glass texture." to
        "背景のサンプリング自体を止め、半透明のプレーンな面で代用します。最も軽快ですがガラスの質感はありません。",

    // Chat colours (section chrome only; the picker is its own table)
    "Chat colors" to "チャットの色",
    "Colors for dark mode" to "ダークモード用の色",
    "Colors for light mode" to "ライトモード用の色",
    "Background" to "背景",
    "Your messages" to "自分のメッセージ",
    "Their messages" to "相手のメッセージ",
    "Background color" to "背景の色",
    "Your message color" to "自分のメッセージの色",
    "Their message color" to "相手のメッセージの色",

    // Connection
    "Connection" to "接続",
    "Connected, live" to "接続済み（リアルタイム）",
    "Connected, checking every few seconds" to "接続済み（数秒ごとに確認中）",
    "Poll unavailable — checking on a timer" to "ポーリング利用不可——タイマーで確認中",
    "Not connected" to "未接続",
    "Last background check: %s" to "最終バックグラウンドチェック: %s",
    "Background check has not run yet" to "バックグラウンドチェックはまだ実行されていません",
    "Copy" to "コピー",

    // Polling
    "Polling" to "ポーリング",
    "How often the app asks LINE for anything new. Shorter waits mean messages land sooner and more requests go out — LINE restricts accounts that poll hard, so the defaults stay well clear of it. Set one to 0 to turn it off." to
        "アプリがLINEに新着を問い合わせる頻度。間隔を短くするとメッセージが早く届く一方、リクエスト数も増えます——LINEはポーリング頻度が高いアカウントを制限するため、デフォルト値には十分な余裕を持たせています。0に設定するとオフになります。",
    "Every way of receiving messages is off, so nothing arrives at all and the connection is stopped. Set the long-poll floor, the fallback check or the safety-net check back above 0." to
        "メッセージを受信する手段がすべてオフになっているため、何も届かず接続も停止しています。ロングポーリングの下限間隔、フォールバックチェック、セーフティネットチェックのいずれかを0より大きい値に戻してください。",
    "Restore all defaults" to "すべてデフォルトに戻す",
    "Restore default" to "デフォルトに戻す",
    "Seconds" to "秒数",
    "0, or %d–%ds · default %ds" to "0、または %d–%d秒 · デフォルト %d秒",
    "default %s" to "デフォルト %s",
    "%ds" to "%d秒",
    "%d min" to "%d分",
    "%d min %ds" to "%d分%d秒",
    "Save" to "保存",
    "Cancel" to "キャンセル",

    // Polling interval labels and descriptions (PollingSettings)
    "Long-poll floor" to "ロングポーリングの下限間隔",
    "Shortest gap between long-poll requests. The poll normally blocks until something happens, so this only takes effect when it returns straight away — it stops a fast endpoint being hammered." to
        "ロングポーリングのリクエスト間隔の最短値。通常このポーリングは何か起こるまでブロックされるため、これが効いてくるのは即座に返ってきた場合だけ——応答の早いエンドポイントへの過剰な連打を防ぐ。",
    "Off" to "オフ",
    "The long-poll does not run at all. Messages arrive only through the fallback and the safety net, if those are still on." to
        "ロングポーリングを一切実行しない。メッセージはフォールバックとセーフティネットが有効な場合のみ届く。",
    "Short-poll interval" to "ショートポーリング間隔",
    "Used when the poll endpoint answers immediately instead of holding the request open. Lower means messages arrive sooner and the account is polled harder." to
        "ポーリング用エンドポイントがリクエストを保持せず即座に応答する場合に使われる。値を小さくするとメッセージは早く届くが、その分アカウントへの負荷が高まる。",
    "Refuse to short-poll. An endpoint that turns out to answer immediately is dropped for the fallback instead." to
        "ショートポーリングを行わない。即座に応答することが判明したエンドポイントは、代わりにフォールバックへ切り替えられる。",
    "Fallback check" to "フォールバックチェック",
    "How often to ask TalkService directly while the long-poll is unavailable." to
        "ロングポーリングが利用できない間、TalkServiceに直接問い合わせる頻度。",
    "No fallback. A long-poll that stops working is left to the safety net." to
        "フォールバックを行わない。ロングポーリングが機能しなくなった場合はセーフティネットに任される。",
    "Fallback session length" to "フォールバック継続時間",
    "How long to stay on the fallback before probing the long-poll again. Probing costs a run through the whole candidate list, so this is deliberately long." to
        "ロングポーリングを再度試す前に、フォールバックにとどまる時間。再試行には候補リスト全体を確認するコストがかかるため、意図的に長めに設定されている。",
    "One check" to "1回のみ",
    "Do not wait: run a single fallback check, then go straight back to probing the long-poll." to
        "待たない: フォールバックチェックを1回だけ実行し、すぐにロングポーリングの再試行に戻る。",
    "Safety-net check" to "セーフティネットチェック",
    "A long-poll with nothing to say and one that is silently broken look identical, so this checks on a timer regardless. One request per tick while the account is idle." to
        "何も起きていないロングポーリングと、静かに壊れているロングポーリングは見分けがつかないため、これは関係なくタイマーでチェックする。アカウントがアイドル状態の間、1ティックにつき1リクエスト。",
    "No safety net. A long-poll that fails silently is not noticed until you open the app." to
        "セーフティネットなし。静かに失敗したロングポーリングは、アプリを開くまで気づかれない。",
    "Safety-net quiet period" to "セーフティネットの休止期間",
    "Skip the safety-net check when the long-poll delivered something this recently. Raising it means the net runs more often." to
        "ロングポーリングが直近でこの時間内に何か配信していれば、セーフティネットチェックをスキップする。値を上げるほどネットが頻繁に働く。",
    "Never skip" to "常に実行",
    "Do not wait: run the safety-net check every time, even while the long-poll is visibly delivering." to
        "待たない: ロングポーリングが正常に配信できている場合でも、毎回セーフティネットチェックを実行する。",
    "On-screen chat refresh" to "表示中チャットの更新",
    "Extra refresh for the conversation you are currently reading, on top of the poll. Costs one request per tick, and stops when you leave the chat or background the app." to
        "現在表示中の会話に対する、通常のポーリングに加えた追加更新。1ティックにつき1リクエストのコストがかかり、チャットを離れるかアプリをバックグラウンドにすると停止する。",
    "No extra refresh. The chat on screen updates no faster than the poll delivers." to
        "追加更新なし。画面上のチャットは通常のポーリングの速度でしか更新されない。",

    // Sign-in
    "Sign-in" to "サインイン",
    "Sign in again automatically" to "自動的に再サインインする",
    "LINE expires the session every few days (hours?). With this on the app signs itself back in — including while it is in the background, so message notifications keep arriving." to
        "LINEは数日ごと（数時間？）にセッションを失効させます。これをオンにすると、バックグラウンド中も含めてアプリが自動的に再サインインするため、メッセージ通知が届き続けます。",
    "No password saved. Sign out and sign in again with \"Stay signed in\" ticked to use this." to
        "パスワードが保存されていません。この機能を使うには、いったんサインアウトして「サインイン状態を保持する」にチェックを入れてサインインし直してください。",
    "Forget saved password" to "保存したパスワードを削除",

    // About / sign out / quit
    "About" to "このアプリについて",
    "Unofficial client built by reverse-engineering LINE's desktop protocol. It violates LINE's terms of service and can get the account restricted or banned. Sealed group chats can be read and written, but sealed media is receive-only." to
        "LINEのデスクトップ版プロトコルをリバースエンジニアリングして作られた非公式クライアントです。LINEの利用規約に違反しており、アカウントが制限または凍結される可能性があります。暗号化されたグループチャットは読み書きできますが、暗号化されたメディアは受信専用です。",
    "Sign out" to "サインアウト",
    "Sign out?" to "サインアウトしますか？",
    "This also deletes the stored E2EE key. Signing back in will need another PIN confirmation on your phone, and messages sealed with the old key become unreadable." to
        "保存されているE2EE鍵も削除されます。再度サインインするにはスマホでもう一度PIN確認が必要になり、古い鍵で暗号化されたメッセージは読めなくなります。",
    "Quit app" to "アプリを終了",
    "Stops the connection and closes the app. You stay signed in, but nothing arrives until you open it again." to
        "接続を停止してアプリを閉じます。サインイン状態は維持されますが、次に開くまで何も届きません。",
    "Quit the app?" to "アプリを終了しますか？",
    "The connection closes and no messages or notifications arrive until you open the app again. You stay signed in." to
        "接続が閉じられ、アプリを開き直すまでメッセージも通知も届きません。サインイン状態は維持されます。",
    "Quit" to "終了",
    "Are you free tonight?" to "今日の夜、空いてる？",
    "I am!" to "空いてるよ！",
    "Custom" to "カスタム",
    "Default" to "デフォルト",
    "Color code" to "カラーコード",
    "OK" to "決定",
    "Reset to default" to "デフォルトに戻す",
)
