require('dotenv').config();

const { REST, Routes } = require('discord.js');
const fs = require('fs');
const path = require('path');

const commands = [];

const commandFiles = fs.readdirSync(path.join(__dirname, 'src/command'))
    .filter(file => file.endsWith('.js'));

for (const file of commandFiles) {
    const command = require(`./src/command/${file}`);
    commands.push(command.data.toJSON());
}

// Correção aqui: removeu { version: '10' }
const rest = new REST().setToken(process.env.ACCESS_TOKEN);

(async () => {
    try {
        console.log('[Deploy] Atualizando comandos...');

        console.log(`Comandos: ${commands.length}`)

        await rest.put(
            Routes.applicationGuildCommands(process.env.CLIENT_ID, process.env.GUILD_ID),
            { body: commands }
        );

        console.log('[Deploy] Comandos atualizados com sucesso!');
    } catch (error) {
        console.error(error);
    }
})();
