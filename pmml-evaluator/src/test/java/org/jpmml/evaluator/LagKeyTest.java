/*
 * Copyright (c) 2026 Villu Ruusmann
 *
 * This file is part of JPMML-Evaluator
 *
 * JPMML-Evaluator is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * JPMML-Evaluator is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with JPMML-Evaluator.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.jpmml.evaluator;

import java.util.Collections;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class LagKeyTest {

	@Test
	public void equals(){
		LagKey lagKey = new LagKey("x", 1, Collections.emptyList());
		LagKey sameLagKey = new LagKey("x", 1, Collections.emptyList());

		assertEquals(lagKey, sameLagKey);
		assertEquals(lagKey.hashCode(), sameLagKey.hashCode());

		assertNotEquals(lagKey, new LagKey("y", 1, Collections.emptyList()));
		assertNotEquals(lagKey, new LagKey("x", 2, Collections.emptyList()));
		assertNotEquals(lagKey, new LagKey("x", 1, Collections.singletonList("z")));

		AggregateLagKey aggregateLagKey = new AggregateLagKey("x", "sum", 1, Collections.emptyList());
		AggregateLagKey sameAggregateLagKey = new AggregateLagKey("x", "sum", 1, Collections.emptyList());

		assertEquals(aggregateLagKey, sameAggregateLagKey);
		assertEquals(aggregateLagKey.hashCode(), sameAggregateLagKey.hashCode());

		assertNotEquals(aggregateLagKey, new AggregateLagKey("x", "avg", 1, Collections.emptyList()));

		assertNotEquals(lagKey, aggregateLagKey);
		assertNotEquals(aggregateLagKey, lagKey);
	}
}