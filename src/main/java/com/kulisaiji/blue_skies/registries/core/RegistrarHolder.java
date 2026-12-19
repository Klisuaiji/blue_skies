package com.kulisaiji.blue_skies.registries.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Put this annotation on a class that has public static {@link RegistrarHandler}
 * fields to have them registered automatically during {@code RegisterEvent}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface RegistrarHolder
{
}
