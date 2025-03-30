package net.server.lands.engine.command.annotation;

import net.server.lands.engine.profile.metadata.group.type.GroupType;
import net.server.lands.engine.server.enums.ServerType;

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

    ServerType server() default ServerType.PROXY;

    boolean onlyPlayer() default true;

    boolean onlyStaffer() default false;

    boolean runAsync() default false;
}
