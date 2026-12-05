def call(String message) {
    if (!message?.trim() || message.length() > 4096) {
        error('Provide a Telegram message of 1 to 4096 characters.')
    }

    withCredentials([
        string(credentialsId: 'telegram-bot-token', variable: 'TELEGRAM_TOKEN'),
        string(credentialsId: 'telegram-chat-id', variable: 'TELEGRAM_CHAT')
    ]) {
        withEnv(["TELEGRAM_MESSAGE=${message}"]) {
            sh(label: 'Send Telegram message', script: '''
                set +x
                curl --silent --show-error --fail --max-time 20 \\
                    --config - \\
                    --data-urlencode "chat_id=$TELEGRAM_CHAT" \\
                    --data-urlencode "text=$TELEGRAM_MESSAGE" \\
                    --output /dev/null <<EOF_URL
url = "https://api.telegram.org/bot${TELEGRAM_TOKEN}/sendMessage"
EOF_URL
            ''')
        }
    }
}
