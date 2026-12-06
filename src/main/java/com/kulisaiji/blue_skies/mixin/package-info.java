/**
 * Mixins.
 *
 * The mod's mixins, split into {@code blue_skies.mixins.json} (common) and
 * {@code blue_skies.client.mixins.json} (client).
 *
 * <p>Rules for this package:
 *
 * <ul>
 *   <li>every mixin forwards to a helper in {@code asm_hooks} instead of containing logic</li>
 *   <li>{@code remap = false} with Mojmap names is used throughout, so the injection points are
 *       readable and do not depend on a refmap</li>
 *   <li>{@code @Overwrite} is not used anywhere; prefer {@code @Inject} with {@code cancellable}
 *       or {@code @ModifyVariable}</li>
 *   <li>{@code require = 0} is not used; a mixin that silently fails to apply hides real breakage</li>
 * </ul>
 */
package com.kulisaiji.blue_skies.mixin;
