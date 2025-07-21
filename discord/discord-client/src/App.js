const { Client, GatewayIntentBits, Collection } = require('discord.js')

const { readdirSync } = require('fs')
const { join } = require('path')

const redis = require('./backend/database/redis/RedisDatabase')

module.exports = class App extends Client {
    constructor() {
        super({
            intents: [GatewayIntentBits.Guilds]
        })

        this.commands = new Collection()
    }

    async ok(token) {
        await this.handleCommands()
        await this.handleListeners()

        this.login(token)
    }

    async handleCommands() {
        const pathToCommand = 'command'

        const files = readdirSync(
            join(
                __dirname,
                pathToCommand
            )
        ).filter(id => id.endsWith('.js'))

        var loaded = 0

        for (const file of files) {
            const command = require(`./${pathToCommand}/${file}`)

            this.commands.set(command.data.name, command)

            loaded++
        }

        console.log(`[Command] ${loaded} comandos carregados com sucesso!`)
    }

    async handleListeners() {
        const pathToListener = 'listener'

        const files = readdirSync(
            join(
                __dirname,
                pathToListener
            )
        ).filter(id => id.endsWith('.js'))

        var loaded = 0

        for (const file of files) {
            const listener = require(`./${pathToListener}/${file}`)

            if (listener.once) {
                this.once(listener.name, (...args) => listener.execute(
                    ...args,
                    this
                ))
            } else {
                this.on(listener.name, (...args) => listener.execute(
                    ...args,
                    this
                ))
            }

            loaded++
        }

        console.log(`[Listener] ${loaded} eventos carregados com sucesso!`)
    }
}