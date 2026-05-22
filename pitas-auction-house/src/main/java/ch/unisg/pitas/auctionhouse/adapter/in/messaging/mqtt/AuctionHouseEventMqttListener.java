package ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt;

import org.eclipse.paho.client.mqttv3.MqttMessage;

/**
 * Interface for MQTT listeners
 */
public interface AuctionHouseEventMqttListener {

    boolean handleEvent(String topic, MqttMessage message);
}
