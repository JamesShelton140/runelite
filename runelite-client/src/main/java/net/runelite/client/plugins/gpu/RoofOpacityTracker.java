/*
 * Copyright (c) 2026, JamesShelton140 <jshelton140@gmail.com>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package net.runelite.client.plugins.gpu;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * Computes the opacity of roofs, including those which were recently hidden and are waiting to be restored.
 */
class RoofOpacityTracker
{
	// roof id -> time the roof was last hidden
	private final Map<Integer, Long> lastHidden = new HashMap<>();

	/**
	 * @param hiddenRoofIds roofs which are currently hidden
	 * @param hiddenOpacity opacity of hidden roofs
	 * @param restoreDelay  time in ns until a roof is restored after it was last hidden
	 * @param fadeIn        whether to fade from hiddenOpacity to fully visible during the restore delay
	 * @param now           current time in ns
	 * @return the opacity of each roof which is not fully visible
	 */
	Map<Integer, Float> update(Set<Integer> hiddenRoofIds, float hiddenOpacity, long restoreDelay, boolean fadeIn, long now)
	{
		if (restoreDelay <= 0L || hiddenOpacity >= 1f)
		{
			lastHidden.clear();
		}

		if (hiddenOpacity >= 1f || (hiddenRoofIds.isEmpty() && lastHidden.isEmpty()))
		{
			return Map.of();
		}

		// This is read from the render threads, so it must not be modified after being returned
		Map<Integer, Float> opacities = new HashMap<>();
		for (int id : hiddenRoofIds)
		{
			opacities.put(id, hiddenOpacity);
			if (restoreDelay > 0L)
			{
				lastHidden.put(id, now);
			}
		}

		for (Iterator<Map.Entry<Integer, Long>> it = lastHidden.entrySet().iterator(); it.hasNext(); )
		{
			Map.Entry<Integer, Long> entry = it.next();
			long elapsed = now - entry.getValue();
			if (elapsed >= restoreDelay)
			{
				it.remove();
				continue;
			}

			float progress = fadeIn ? (float) elapsed / restoreDelay : 0f;
			opacities.put(entry.getKey(), hiddenOpacity + (1f - hiddenOpacity) * progress);
		}
		return opacities;
	}

	/**
	 * Move the roofs to their ids in a new scene. Roofs which aren't in the new scene are forgotten.
	 */
	void remap(Map<Integer, Integer> newIds)
	{
		Map<Integer, Long> old = new HashMap<>(lastHidden);
		lastHidden.clear();
		old.forEach((id, time) ->
		{
			Integer newId = newIds.get(id);
			if (newId != null)
			{
				// if roofs were merged, keep the most recent time
				lastHidden.merge(newId, time, (a, b) -> a - b > 0 ? a : b);
			}
		});
	}
}
