package br.minecraft.nord.engine.command.annotation;

import br.minecraft.nord.engine.profile.metadata.group.type.GroupType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Command {

    String name();

    String[] aliases() default {};

    String usage() default "";

    String description() default "";

    String permission() default "";

    GroupType group() default GroupType.DEFAULT;

    boolean onlyPlayer() default true;

    boolean onlyStaffer() default false;

    boolean runAsync() default false;
}
