package com.thehecklers.sburrestdemo.web;

import com.thehecklers.sburrestdemo.Coffee;

/**
 * Контракт сообщения главы 7 и одновременно JSON для WebSocket-ленты.
 *
 * Coffee — JPA-сущность без публичных сеттеров, поэтому для JSON-обмена
 * используется отдельный record: Jackson восстановит его через конструктор.
 */
public record CoffeeMessage(String id, String name) {

    static CoffeeMessage from(Coffee coffee) {
        return new CoffeeMessage(coffee.getId(), coffee.getName());
    }
}
