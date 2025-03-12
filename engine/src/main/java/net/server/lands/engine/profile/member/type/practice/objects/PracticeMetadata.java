package net.server.lands.engine.profile.member.type.practice.objects;

import lombok.Getter;
import lombok.Setter;
import net.server.lands.engine.profile.member.type.practice.objects.toggle.PracticeToggle;

@Getter
@Setter
public class PracticeMetadata {

    private PracticeToggle toggle = new PracticeToggle();
}
