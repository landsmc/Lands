package net.server.lands.engine.api.packet.benefits;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PacketBenefits {

    private final List<String> giveCommands, removeCommands;
}
