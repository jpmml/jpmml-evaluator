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

import java.util.Objects;

abstract
class ExpressionKey {

	ExpressionKey(){
	}

	abstract
	public String getName();

	@Override
	public int hashCode(){
		int result = 1;

		result += (31 * result) + getName().hashCode();

		return result;
	}

	@Override
	public boolean equals(Object object){

		if(object instanceof ExpressionKey){
			ExpressionKey that = (ExpressionKey)object;

			if(Objects.equals(this.getClass(), that.getClass())){
				return Objects.equals(this.getName(), that.getName());
			}
		}

		return false;
	}
}