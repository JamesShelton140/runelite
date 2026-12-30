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

import java.util.Map;
import java.util.Set;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class RoofOpacityTrackerTest
{
	private static final Set<Integer> NONE = Set.of();

	private final RoofOpacityTracker tracker = new RoofOpacityTracker();

	@Test
	public void testNoDelay()
	{
		assertEquals(Map.of(1, 0f), tracker.update(Set.of(1), 0f, 0, false, 0));
		assertEquals(Map.of(), tracker.update(NONE, 0f, 0, false, 0));
		assertEquals(Map.of(1, .25f), tracker.update(Set.of(1), .25f, 0, false, 0));
		assertEquals(Map.of(), tracker.update(Set.of(1), 1f, 100, false, 0));
	}

	@Test
	public void testDelay()
	{
		tracker.update(Set.of(1, 2), .5f, 100, false, 0);
		assertEquals(Map.of(1, .5f, 2, .5f), tracker.update(Set.of(2), .5f, 100, false, 50));
		assertEquals(Map.of(1, .5f, 2, .5f), tracker.update(NONE, .5f, 100, false, 99));
		assertEquals(Map.of(2, .5f), tracker.update(NONE, .5f, 100, false, 100));
		assertEquals(Map.of(), tracker.update(NONE, .5f, 100, false, 150));
	}

	@Test
	public void testRehideResetsDelay()
	{
		tracker.update(Set.of(1), 0f, 100, false, 0);
		tracker.update(NONE, 0f, 100, false, 90);
		tracker.update(Set.of(1), 0f, 100, false, 95);
		assertEquals(Map.of(1, 0f), tracker.update(NONE, 0f, 100, false, 194));
		assertEquals(Map.of(), tracker.update(NONE, 0f, 100, false, 195));
	}

	@Test
	public void testRemap()
	{
		tracker.update(Set.of(1, 2, 3), 0f, 100, false, 0);
		tracker.update(Set.of(2), 0f, 100, false, 50);
		// 1 and 2 merge into 5, 3 is no longer in the scene
		tracker.remap(Map.of(1, 5, 2, 5));
		assertEquals(Map.of(5, 0f), tracker.update(NONE, 0f, 100, false, 149));
		assertEquals(Map.of(), tracker.update(NONE, 0f, 100, false, 150));
	}

	@Test
	public void testFadeIn()
	{
		assertEquals(Map.of(1, .5f), tracker.update(Set.of(1), .5f, 100, true, 0));
		assertEquals(Map.of(1, .625f), tracker.update(NONE, .5f, 100, true, 25));
		assertEquals(Map.of(1, .75f), tracker.update(NONE, .5f, 100, true, 50));
		// hiding the roof again restarts the fade
		assertEquals(Map.of(1, .5f), tracker.update(Set.of(1), .5f, 100, true, 60));
		assertEquals(Map.of(1, .75f), tracker.update(NONE, .5f, 100, true, 110));
		assertEquals(Map.of(), tracker.update(NONE, .5f, 100, true, 160));
	}
}
