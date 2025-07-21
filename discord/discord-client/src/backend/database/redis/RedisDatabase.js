const redis = require('redis');

class RedisDatabase {
    constructor() {
        this.subscriber = redis.createClient();
        this.publisher = redis.createClient();

        this.connect();
    }

    connect() {
        this.subscriber.on('error', (err) => console.error('[Redis SUB error]', err));
        this.publisher.on('error', (err) => console.error('[Redis PUB error]', err));

        this.subscriber.connect().then(() => {
            console.log('[Redis SUB] Conectado com sucesso');
        });

        this.publisher.connect().then(() => {
            console.log('[Redis PUB] Conectado com sucesso');
        });
    }


    subscribe(channel, callback) {
        this.subscriber.subscribe(channel, (message) => {
            console.log(`[Redis] Mensagem recebida em "${channel}":`, message);
            callback(message);
        });
    }


    publish(channel, message) {
        this.publisher.publish(channel, message);
    }
}

module.exports = new RedisDatabase();
