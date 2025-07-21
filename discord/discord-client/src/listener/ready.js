module.exports = {
    name: 'ready',
    once: true,

    execute(client) {
        client.user.setActivity({
            name: 'Gerenciamento de dados! 🚀'
        })
        console.log(`[Client] Conectado em ${client.user.tag}!`)
    }
}