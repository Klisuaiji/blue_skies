/**
 * Data files.
 *
 * Codec-backed data files and the managers that load them.
 *
 * <ul>
 *   <li>{@code objects} - the record types, with their {@code MapCodec}s</li>
 *   <li>{@code managers} - the reload listeners that keep a typed map for each data directory</li>
 *   <li>{@code providers} - the datagen providers that write the JSON files</li>
 * </ul>
 *
 * <p>Every reload listener extends a shared base that handles the directory, the error reporting and
 * the "keep the previous data if a file fails" rule.
 */
package com.kulisaiji.blue_skies.data;
