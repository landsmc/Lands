package br.lands.dev.engine.member.type.practice.objects.toggle;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PracticeToggle {

    private boolean spectatorEnabled = true, autoMatchEnabled = true;
}
