/**
 * Registry objects.
 *
 * Every registry entry the mod owns, one class per registry.
 *
 * <p>Registration happens during {@code RegisterEvent}: {@code SkiesRegistry} receives the event and
 * forwards it to the class that owns that registry. The classes are deliberately plain static
 * fields, because they have to be usable as {@code Supplier}s from content code before the registry
 * event runs.
 *
 * <p>A few of them register eagerly in a static initialiser and rely on being first loaded inside
 * the registration window. That works, but it is fragile; new code should use the deferred pattern
 * already used by {@code SkiesBlocks} and {@code SkiesItems}.
 */
package com.kulisaiji.blue_skies.registries;
