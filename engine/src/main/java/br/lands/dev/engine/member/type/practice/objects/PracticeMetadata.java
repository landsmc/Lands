package br.lands.dev.engine.member.type.practice.objects;

import lombok.Getter;
import lombok.Setter;
import br.lands.dev.engine.member.type.practice.objects.toggle.PracticeToggle;

@Getter
@Setter
public class PracticeMetadata {

    private PracticeToggle toggle = new PracticeToggle();
}
