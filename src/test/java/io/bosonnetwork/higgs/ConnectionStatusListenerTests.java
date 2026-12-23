/*
 * Copyright (c) 2026 -      bosonnetwork.io
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package io.bosonnetwork.higgs;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.vertx.core.Vertx;
import io.vertx.junit5.VertxExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import io.bosonnetwork.ConnectionStatusListener;
import io.bosonnetwork.Id;
import io.bosonnetwork.ListenerRegistration;
import io.bosonnetwork.crypto.Signature;

@ExtendWith(VertxExtension.class)
class ConnectionStatusListenerTests {
	private HiggsNode client(Vertx vertx) {
		return HiggsNode.builder()
				.vertx(vertx)
				.userKey(Signature.KeyPair.random())
				.deviceKey(Signature.KeyPair.random())
				.gatewayPeerId(Id.random())
				.gatewayUrl("http://127.0.0.1:8080")
				.build();
	}

	@Test
	void addConnectionStatusListenerRejectsNull(Vertx vertx) {
		var node = client(vertx);
		assertThrows(NullPointerException.class, () -> node.addConnectionStatusListener(null));
	}

	@Test
	void addConnectionStatusListenerReturnsNoopRegistration(Vertx vertx) {
		var node = client(vertx);
		var registration = node.addConnectionStatusListener(new ConnectionStatusListener() {});
		assertSame(ListenerRegistration.NOOP, registration);
		assertDoesNotThrow(() -> {
			try (ListenerRegistration reg = node.addConnectionStatusListener(new ConnectionStatusListener() {})) {
				reg.close();
			}
			registration.close();
		});
	}
}
