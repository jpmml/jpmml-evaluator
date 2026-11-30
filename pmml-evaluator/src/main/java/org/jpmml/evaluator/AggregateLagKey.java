/*
 * Copyright (c) 2025 Villu Ruusmann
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

import java.util.List;
import java.util.Objects;

class AggregateLagKey extends LagKey {

	private String function = null;


	AggregateLagKey(String name, String function, int n, List<String> blockIndicatorFields){
		super(name, n, blockIndicatorFields);

		setFunction(function);
	}

	@Override
	public int hashCode(){
		int result = super.hashCode();

		result += (31 * result) + getFunction().hashCode();

		return result;
	}

	@Override
	public boolean equals(Object object){

		if(object instanceof AggregateLagKey){
			AggregateLagKey that = (AggregateLagKey)object;

			return super.equals(that) && Objects.equals(this.getFunction(), that.getFunction());
		}

		return false;
	}

	public String getFunction(){
		return this.function;
	}

	private void setFunction(String function){
		this.function = Objects.requireNonNull(function);
	}
}