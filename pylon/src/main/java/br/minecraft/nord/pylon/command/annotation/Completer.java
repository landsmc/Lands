package br.minecraft.nord.pylon.command.annotation;

import br.minecraft.nord.pylon.profile.metadata.group.type.GroupType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Completer {

    String name();

    String[] subCommands() default {};

    String permission() default "";

    GroupType group() default GroupType.DEFAULT;
}
