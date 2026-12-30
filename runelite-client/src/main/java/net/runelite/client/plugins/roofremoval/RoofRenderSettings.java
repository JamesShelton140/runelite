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
package net.runelite.client.plugins.roofremoval;

import javax.inject.Singleton;
import lombok.Getter;
import lombok.Setter;

/**
 * Controls how renderers draw roofs which have been hidden by roof removal. The defaults match the
 * behavior of the client, which is to not draw hidden roofs at all.
 */
@Singleton
@Getter
@Setter
public class RoofRenderSettings
{
	/**
	 * Opacity of hidden roofs, from 0 (not drawn) to 1 (fully visible).
	 */
	private volatile float hiddenOpacity;

	/**
	 * Time in milliseconds until a roof is restored after it is no longer hidden.
	 */
	private volatile long restoreDelay;

	/**
	 * Whether roofs linearly fade from the hidden opacity to fully visible during the restore delay.
	 */
	private volatile boolean fadeIn;

	public void reset()
	{
		hiddenOpacity = 0f;
		restoreDelay = 0L;
		fadeIn = false;
	}
}
