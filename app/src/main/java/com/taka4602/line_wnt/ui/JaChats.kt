package com.taka4602.line_wnt.ui

/** Japanese strings: Chats. Keyed by the English source string. */
val JaChats: Map<String, String> = mapOf(
    // ChatsScreen: empty state
    "No conversations yet" to "まだ会話がありません",
    "Chats appear here once there is a message in them. Pull the refresh button above if you expected something." to
        "メッセージのやり取りが始まると、ここにチャットが表示されます。何か表示されるはずなのに出てこない場合は、上の更新ボタンを押してください。",
    // ChatsScreen: row long-press menus (glass card + stock dropdown)
    "Mark as read" to "既読にする",
    "Clear badge" to "バッジをクリア",
    // ChatsScreen: preview prefix for own messages (sheet #33)
    "You: " to "自分: ",
    // LineTypes: content-type labels
    "Image" to "画像",
    "Video" to "動画",
    "Audio" to "音声",
    "Call" to "通話",
    "Sticker" to "スタンプ",
    "Gift" to "ギフト",
    "Contact" to "連絡先",
    "File" to "ファイル",
    "Location" to "位置情報",
    "Flex" to "Flex",
    "Type %d" to "タイプ %d",
    // LineTypes: message previews
    "[Unsent]" to "[送信取消済み]",
    "[Encrypted]" to "[暗号化]",
)
