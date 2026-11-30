/*
 * Copyright (c) 2013 Villu Ruusmann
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

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.google.common.collect.ArrayTable;
import com.google.common.collect.Lists;
import org.dmg.pmml.Aggregate;
import org.dmg.pmml.Apply;
import org.dmg.pmml.Constant;
import org.dmg.pmml.DataDictionary;
import org.dmg.pmml.DataField;
import org.dmg.pmml.DataType;
import org.dmg.pmml.DefineFunction;
import org.dmg.pmml.Discretize;
import org.dmg.pmml.Error;
import org.dmg.pmml.Expression;
import org.dmg.pmml.FieldColumnPair;
import org.dmg.pmml.FieldRef;
import org.dmg.pmml.InlineTable;
import org.dmg.pmml.Interval;
import org.dmg.pmml.InvalidValueTreatmentMethod;
import org.dmg.pmml.Lag;
import org.dmg.pmml.MapValues;
import org.dmg.pmml.MiningField;
import org.dmg.pmml.MiningFunction;
import org.dmg.pmml.MiningSchema;
import org.dmg.pmml.NamespacePrefixes;
import org.dmg.pmml.NormContinuous;
import org.dmg.pmml.NormDiscrete;
import org.dmg.pmml.OpType;
import org.dmg.pmml.Output;
import org.dmg.pmml.OutputField;
import org.dmg.pmml.PMML;
import org.dmg.pmml.PMMLConstants;
import org.dmg.pmml.PMMLFunctions;
import org.dmg.pmml.ParameterField;
import org.dmg.pmml.ResultFeature;
import org.dmg.pmml.TextIndex;
import org.dmg.pmml.TextIndex.CountHits;
import org.dmg.pmml.TextIndexNormalization;
import org.jpmml.evaluator.functions.EchoFunction;
import org.jpmml.evaluator.java.JavaModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ExpressionUtilTest {

	@Test
	public void evaluateConstant(){
		Constant emptyString = new Constant();

		assertEquals("", evaluate(emptyString));

		emptyString.setDataType(DataType.STRING);

		assertEquals("", evaluate(emptyString));

		emptyString.setMissing(true);

		assertEquals(null, evaluate(emptyString));

		Constant stringThree = new Constant("3")
			.setDataType(DataType.STRING);

		assertEquals("3", evaluate(stringThree));

		stringThree.setMissing(true);

		assertEquals(null, evaluate(stringThree));

		Constant emptyInteger = new Constant()
			.setDataType(DataType.INTEGER);

		assertEquals(null, evaluate(emptyInteger));

		Constant integerThree = new Constant("3")
			.setDataType(DataType.INTEGER);

		assertEquals(3, evaluate(integerThree));

		integerThree.setMissing(true);

		assertEquals(null, evaluate(integerThree));

		Constant floatThree = new Constant("3")
			.setDataType(DataType.FLOAT);

		assertEquals(3f, evaluate(floatThree));

		floatThree.setMissing(true);

		assertEquals(null, evaluate(floatThree));

		Constant doubleThree = new Constant("3")
			.setDataType(DataType.DOUBLE);

		assertEquals(3d, evaluate(doubleThree));

		doubleThree.setMissing(true);

		assertEquals(null, evaluate(doubleThree));
	}

	@Test
	public void evaluateConstantNaN(){
		Constant constant = new Constant(PMMLConstants.NOT_A_NUMBER);

		assertEquals(Double.NaN, evaluate(constant));

		constant.setDataType(DataType.FLOAT);

		assertEquals(Float.NaN, evaluate(constant));
	}

	@Test
	public void evaluateFieldRef(){
		FieldRef fieldRef = new FieldRef("x");

		assertEquals("3", evaluate(fieldRef, "x", "3"));
		assertEquals(null, evaluate(fieldRef, "x", null));

		fieldRef.setMapMissingTo("Missing");

		assertEquals("Missing", evaluate(fieldRef, "x", null));
	}

	@Test
	public void evaluateNormContinuous(){
		NormContinuous normContinuous = new NormContinuous("x", null)
			.setMapMissingTo(5d);

		assertEquals(5d, evaluate(normContinuous, "x", null));
	}

	@Test
	public void evaluateNormDiscrete(){
		Double equals = 1d;
		Double notEquals = 0d;

		NormDiscrete stringThree = new NormDiscrete("x", "3");

		assertEquals(equals, evaluate(stringThree, "x", "3"));
		assertEquals(notEquals, evaluate(stringThree, "x", "1"));

		stringThree.setMapMissingTo(5d);

		assertEquals(5d, evaluate(stringThree, "x", null));

		NormDiscrete integerThree = new NormDiscrete("x", "3");

		assertEquals(equals, evaluate(integerThree, "x", 3));
		assertEquals(notEquals, evaluate(integerThree, "x", 1));

		NormDiscrete floatThree = new NormDiscrete("x", "3.0");

		assertEquals(equals, evaluate(floatThree, "x", 3f));
		assertEquals(notEquals, evaluate(floatThree, "x", 1f));
	}

	@Test
	public void evaluateDiscretize(){
		Discretize discretize = new Discretize("x");

		assertEquals(null, evaluate(discretize, "x", null));

		discretize.setMapMissingTo("Missing");

		assertEquals("Missing", evaluate(discretize, "x", null));
		assertEquals(null, evaluate(discretize, "x", 3));

		discretize.setDefaultValue("Default");

		assertEquals("Default", evaluate(discretize, "x", 3));
	}

	@Test
	public void evaluateMapValues(){
		List<List<String>> rows = Arrays.asList(
			Arrays.asList("0", "zero"),
			Arrays.asList("1", "one")
		);

		MapValues mapValues = new MapValues(NamespacePrefixes.JPMML_INLINETABLE + ":output", createInlineTable(rows, Arrays.asList(NamespacePrefixes.JPMML_INLINETABLE + ":input", NamespacePrefixes.JPMML_INLINETABLE + ":output")))
			.addFieldColumnPairs(new FieldColumnPair("x", NamespacePrefixes.JPMML_INLINETABLE + ":input"));

		assertEquals("zero", evaluate(mapValues, "x", "0"));
		assertEquals("one", evaluate(mapValues, "x", "1"));
		assertEquals(null, evaluate(mapValues, "x", "3"));

		assertEquals(null, evaluate(mapValues, "x", null));

		mapValues.setMapMissingTo("Missing");

		assertEquals("Missing", evaluate(mapValues, "x", null));

		mapValues.setDefaultValue("Default");

		assertEquals("Default", evaluate(mapValues, "x", "3"));
	}

	@Test
	public void evaluateTextIndex(){
		TextIndex textIndex = new TextIndex("x", new Constant("user friendly"))
			.setWordSeparatorCharacterRE("[\\s\\-]");

		assertEquals(null, evaluate(textIndex, "x", null));

		assertEquals(1, evaluate(textIndex, "x", "user friendly"));
		assertEquals(1, evaluate(textIndex, "x", "user-friendly"));

		textIndex = new TextIndex("x", new Constant("brown fox"));

		String text = "The quick browny foxy jumps over the lazy dog. The brown fox runs away and to be with another brown foxy.";

		textIndex.setMaxLevenshteinDistance(0);

		assertEquals(1, evaluate(textIndex, "x", text));

		textIndex.setMaxLevenshteinDistance(1);

		assertEquals(2, evaluate(textIndex, "x", text));

		textIndex.setMaxLevenshteinDistance(2);

		assertEquals(3, evaluate(textIndex, "x", text));

		textIndex = new TextIndex("x", new Constant("dog"))
			.setMaxLevenshteinDistance(1);

		text = "I have a doog. My dog is white. The doog is friendly.";

		textIndex.setCountHits(CountHits.ALL_HITS);

		assertEquals(3, evaluate(textIndex, "x", text));

		textIndex.setCountHits(CountHits.BEST_HITS);

		assertEquals(1, evaluate(textIndex, "x", text));

		textIndex = new TextIndex("x", new Constant("sun"))
			.setCaseSensitive(false);

		text = "The Sun was setting while the captain's son reached the bounty island, minutes after their ship had sunk to the bottom of the ocean.";

		textIndex.setMaxLevenshteinDistance(0);

		assertEquals(1, evaluate(textIndex, "x", text));

		textIndex.setMaxLevenshteinDistance(1);

		assertEquals(3, evaluate(textIndex, "x", text));
	}

	@Test
	public void evaluateTextIndexNormalization(){
		TextIndexNormalization stepOne = new TextIndexNormalization();

		List<List<String>> cells = Arrays.asList(
			Arrays.asList("interfaces?", "interface", "true"),
			Arrays.asList("is|are|seem(ed|s?)|were", "be", "true"),
			Arrays.asList("user friendl(y|iness)", "user_friendly", "true")
		);

		stepOne.setInlineTable(createInlineTable(cells, stepOne));

		TextIndexNormalization stepTwo = new TextIndexNormalization()
			.setInField("re")
			.setOutField("feature");

		cells = Arrays.asList(
			Arrays.asList("interface be (user_friendly|well designed|excellent)", "ui_good", "true")
		);

		stepTwo.setInlineTable(createInlineTable(cells, stepTwo));

		TextIndex textIndex = new TextIndex("x", new Constant("ui_good"))
			.setLocalTermWeights(TextIndex.LocalTermWeights.BINARY)
			.setCaseSensitive(false)
			.addTextIndexNormalizations(stepOne, stepTwo);

		assertEquals(1, evaluate(textIndex, "x", "Testing the app for a few days convinced me the interfaces are excellent!"));
	}

	@Test
	public void evaluateApplyValue(){
		Apply apply = new Apply(PMMLFunctions.EQUAL)
			.addExpressions(new FieldRef("x"), new Constant(1));

		MissingArgumentException exception = assertThrows(MissingArgumentException.class, () -> evaluate(apply, "x", null));

		assertSame(apply, exception.getContext());
		assertEquals(0, exception.getIndex());
	}

	@Test
	public void evaluateApplyArithmetic(){
		Apply apply = new Apply(PMMLFunctions.DIVIDE)
			.addExpressions(new FieldRef("x"), new Constant("0"));

		assertEquals(null, evaluate(apply, "x", null));

		apply.setDefaultValue("-1");

		assertEquals("-1", evaluate(apply, "x", null));

		apply.setMapMissingTo("missing");

		assertEquals("missing", evaluate(apply, "x", null));

		apply.setInvalidValueTreatment(InvalidValueTreatmentMethod.RETURN_INVALID);

		ApplyException exception = assertThrows(ApplyException.class, () -> evaluate(apply, "x", 1));

		assertSame(apply, exception.getContext());
		assertInstanceOf(UndefinedResultException.class, exception.getCause());

		apply.setInvalidValueTreatment(InvalidValueTreatmentMethod.AS_IS);

		assertThrows(UndefinedResultException.class, () -> evaluate(apply, "x", 1));

		apply.setInvalidValueTreatment(InvalidValueTreatmentMethod.AS_MISSING);

		assertEquals("-1", evaluate(apply, "x", 1));
	}

	@Test
	public void evaluateApplyMath(){
		Apply apply = new Apply(PMMLFunctions.SQRT)
			.addExpressions(new FieldRef("x"));

		apply.setInvalidValueTreatment(InvalidValueTreatmentMethod.RETURN_INVALID);

		assertThrows(EvaluationException.class, () -> evaluate(apply, "x", -1d));

		apply.setInvalidValueTreatment(InvalidValueTreatmentMethod.AS_IS);

		assertEquals(Double.NaN, evaluate(apply, "x", -1d));

		apply.setInvalidValueTreatment(InvalidValueTreatmentMethod.AS_MISSING);

		assertEquals(null, evaluate(apply, "x", -1d));
	}

	@Test
	public void evaluateApplyString(){
		Apply apply = new Apply(PMMLFunctions.SUBSTRING)
			.addExpressions(new FieldRef("x"), new Constant(1), new Constant(-1));

		InvalidArgumentException exception = assertThrows(InvalidArgumentException.class, () -> evaluate(apply, "x", "Hello World"));

		assertSame(apply, exception.getContext());
		assertEquals(2, exception.getIndex());
	}

	@Test
	public void evaluateApplyCondition(){
		Apply condition = new Apply(PMMLFunctions.ISNOTMISSING)
			.addExpressions(new FieldRef("x"));

		Apply apply = new Apply(PMMLFunctions.IF)
			.addExpressions(condition);

		InvalidArgumentListException exception = assertThrows(InvalidArgumentListException.class, () -> evaluate(apply, "x", null));

		assertSame(apply, exception.getContext());

		Expression thenPart = new Apply(PMMLFunctions.ABS)
			.addExpressions(new FieldRef("x"));

		apply.addExpressions(thenPart);

		assertEquals(1, evaluate(apply, "x", 1));
		assertEquals(1, evaluate(apply, "x", -1));

		assertEquals(null, evaluate(apply, "x", null));

		Expression elsePart = new Constant("-1")
			.setDataType(DataType.DOUBLE);

		apply.addExpressions(elsePart);

		assertEquals(-1d, evaluate(apply, "x", null));

		apply.addExpressions(new FieldRef("x"));

		exception = assertThrows(InvalidArgumentListException.class, () -> evaluate(apply, "x", null));

		assertSame(apply, exception.getContext());
	}

	@Test
	public void evaluateApplyUserDefinedFunction(){
		ParameterField parameterField = new ParameterField("input");

		Expression expression = new Apply(PMMLFunctions.IF)
			.addExpressions(new Apply(PMMLFunctions.ISMISSING)
				.addExpressions(new FieldRef(parameterField)))
			.addExpressions(new Constant("missing"), new Constant("not missing"));

		DefineFunction defineFunction = new DefineFunction("format", OpType.CATEGORICAL, DataType.STRING, null, expression)
			.addParameterFields(parameterField);

		FieldRef fieldRef = new FieldRef("x");

		Apply apply = new Apply(defineFunction.requireName())
			.addExpressions(fieldRef);

		EvaluationContext context = new VirtualEvaluationContext(){

			@Override
			public DefineFunction getDefineFunction(String name){

				if(Objects.equals(name, defineFunction.requireName())){
					return defineFunction;
				}

				return super.getDefineFunction(name);
			}
		};

		context.declareInternal("x", FieldValues.MISSING_VALUE);

		assertEquals("missing", evaluate(apply, context));

		context.reset(true);

		context.declareInternal("x", FieldValues.CATEGORICAL_BOOLEAN_TRUE);

		assertEquals("not missing", evaluate(apply, context));

		assertThrows(DuplicateFieldValueException.class, () -> context.declareInternal("x", FieldValues.CATEGORICAL_BOOLEAN_FALSE));

		apply
			.addExpressions(fieldRef);

		assertThrows(InvalidArgumentListException.class, () -> evaluate(apply, context));
	}

	@Test
	public void evaluateApplyJavaFunction(){
		FieldRef fieldRef = new FieldRef("x");

		Apply apply = new Apply(EchoFunction.class.getName())
			.addExpressions(fieldRef);

		EvaluationException exception = assertThrows(EvaluationException.class, () -> evaluate(apply));

		assertSame(fieldRef, exception.getContext());

		assertEquals("Hello World!", evaluate(apply, "x", "Hello World!"));
	}

	@Test
	public void evaluateToMissingValue(){
		Constant falseConstant = new Constant(false)
			.setDataType(DataType.BOOLEAN);

		Apply apply = new Apply(PMMLFunctions.IF)
			.addExpressions(falseConstant, falseConstant);

		assertEquals(null, evaluate(apply));

		Constant integerOne = new Constant("1");
		Constant integerZero = new Constant("0");

		apply = new Apply(PMMLFunctions.DIVIDE)
			.setInvalidValueTreatment(InvalidValueTreatmentMethod.AS_MISSING)
			.addExpressions(integerOne, integerZero);

		assertEquals(null, evaluate(apply));

		integerOne
			.setValue(1)
			.setDataType(DataType.INTEGER);

		integerZero
			.setValue(0)
			.setDataType(DataType.INTEGER);

		assertEquals(null, evaluate(apply));
	}

	@Test
	public void evaluateAggregateArithmetic(){
		List<Integer> values = Arrays.asList(1, 2, 3);

		Aggregate aggregate = new Aggregate("x", Aggregate.Function.COUNT);

		assertEquals(3, evaluate(aggregate, "x", values));

		aggregate.setFunction(Aggregate.Function.SUM);

		assertEquals(6, evaluate(aggregate, "x", values));

		aggregate.setFunction(Aggregate.Function.AVERAGE);

		assertEquals(2d, evaluate(aggregate, "x", values));
	}

	@Test
	public void evaluateAggregate(){
		TypeInfo typeInfo = new SimpleTypeInfo(OpType.ORDINAL, DataType.DATE);

		List<?> values = Arrays.asList(TypeUtil.parse(DataType.DATE, "2013-01-01"), TypeUtil.parse(DataType.DATE, "2013-02-01"), TypeUtil.parse(DataType.DATE, "2013-03-01"));

		Map<String, FieldValue> arguments = Collections.singletonMap("x", FieldValue.create(typeInfo, values));

		Aggregate aggregate = new Aggregate("x", Aggregate.Function.COUNT);

		assertEquals(3, evaluate(aggregate, arguments));

		aggregate.setFunction(Aggregate.Function.MIN);

		assertEquals(values.get(0), evaluate(aggregate, arguments));

		aggregate.setFunction(Aggregate.Function.MAX);

		assertEquals(values.get(2), evaluate(aggregate, arguments));

		typeInfo = new SimpleTypeInfo(OpType.ORDINAL, DataType.DATE, Lists.reverse(values));

		arguments = Collections.singletonMap("x", FieldValue.create(typeInfo, values));

		aggregate.setFunction(Aggregate.Function.MIN);

		assertEquals(values.get(2), evaluate(aggregate, arguments));

		aggregate.setFunction(Aggregate.Function.MAX);

		assertEquals(values.get(0), evaluate(aggregate, arguments));
	}

	@Test
	public void evaluateLag(){
		DataField dataField = new DataField("x", OpType.CATEGORICAL, DataType.INTEGER);

		DataDictionary dataDictionary = new DataDictionary()
			.addDataFields(dataField);

		MiningField miningField = new MiningField("x");

		MiningSchema miningSchema = new MiningSchema()
			.addMiningFields(miningField);

		Lag lag = new Lag("x");

		OutputField outputField = new OutputField("lag", OpType.CATEGORICAL, DataType.INTEGER)
			.setResultFeature(ResultFeature.TRANSFORMED_VALUE)
			.setExpression(lag);

		Output output = new Output()
			.addOutputFields(outputField);

		JavaModel javaModel = new JavaModel(MiningFunction.REGRESSION, miningSchema){

			@Override
			protected <V extends Number> Map<String, ?> evaluateRegression(ValueFactory<V> valueFactory, EvaluationContext context){
				return Collections.singletonMap(null, null);
			}
		}
			.setOutput(output);

		PMML pmml = new PMML()
			.setDataDictionary(dataDictionary)
			.addModels(javaModel);

		ModelEvaluator<?> modelEvaluator = new ModelEvaluatorBuilder(pmml)
			.build();

		Map<String, Object> arguments = Collections.emptyMap();

		ModelEvaluationContext context = modelEvaluator.createEvaluationContext();
		context.setArguments(arguments);

		EvaluationException exception = assertThrows(EvaluationException.class, () -> evaluate(lag, context));

		assertTrue((exception.getMessage()).contains(LaggableMap.class.getName()));

		context.reset(true);

		arguments = new AbstractLaggableMap<>(){

			@Override
			public Object getLagged(String key, int n, List<String> blockIndicatorKeys){
				return -n;
			}
		};

		context.setArguments(arguments);

		assertEquals(-1, evaluate(lag, context));

		lag.setN(3);

		assertEquals(-3, evaluate(lag, context));

		Table argumentsTable = new Table(Collections.singletonList("x"), 5);
		argumentsTable.setValues("x", Arrays.asList(1, 2, 3, 4, 5));

		Table resultsTable = argumentsTable.stream()
			.map(new EvaluatorFunction(modelEvaluator))
			.collect(new TableCollector());

		assertEquals(Arrays.asList(null, null, null, 1, 2), resultsTable.getValues("lag"));

		lag.setAggregate(Lag.Aggregate.SUM);

		context.reset(true);

		arguments = Collections.emptyMap();

		context.setArguments(arguments);

		exception = assertThrows(EvaluationException.class, () -> evaluate(lag, context));

		assertTrue((exception.getMessage()).contains(AggregableMap.class.getName()));

		context.reset(true);

		arguments = new AbstractAggregableMap<>(){

			private List<Integer> values = Arrays.asList(1, 2, 3, 4, 5);


			@Override
			public Object getAggregated(String key, String function, int n, List<String> blockIndicatorKeys){
				List<Integer> windowValues = this.values.subList(this.values.size() - n, this.values.size());

				switch(function){
					case "sum":
						return windowValues.stream()
							.mapToInt(Integer::intValue)
							.sum();
					default:
						throw new IllegalArgumentException(function);
				}
			}
		};

		context.setArguments(arguments);

		assertEquals((3 + 4 + 5), evaluate(lag, context));

		resultsTable = argumentsTable.stream()
			.map(new EvaluatorFunction(modelEvaluator))
			.collect(new TableCollector());

		assertEquals(Arrays.asList(null, 1, 3, 6, 9), resultsTable.getValues("lag"));
	}

	@Test
	public void evaluateLagAggregate(){
		Interval interval = new Interval(Interval.Closure.CLOSED_CLOSED, 1, 5);

		DataField dataField = new DataField("x", OpType.CONTINUOUS, DataType.INTEGER)
			.addIntervals(interval);

		DataDictionary dataDictionary = new DataDictionary()
			.addDataFields(dataField);

		MiningSchema miningSchema = new MiningSchema()
			.addMiningFields(new MiningField(dataField.requireName()));

		Lag lag = new Lag(dataField.requireName())
			.setN(2)
			.setAggregate(Lag.Aggregate.AVG);

		OutputField outputField = new OutputField("lag", OpType.CONTINUOUS, DataType.DOUBLE)
			.setResultFeature(ResultFeature.TRANSFORMED_VALUE)
			.setExpression(lag);

		Output output = new Output()
			.addOutputFields(outputField);

		JavaModel javaModel = new JavaModel(MiningFunction.REGRESSION, miningSchema){

			@Override
			protected <V extends Number> Map<String, ?> evaluateRegression(ValueFactory<V> valueFactory, EvaluationContext context){
				return Collections.singletonMap(null, null);
			}
		}
			.setOutput(output);

		PMML pmml = new PMML()
			.setDataDictionary(dataDictionary)
			.addModels(javaModel);

		Evaluator evaluator = new ModelEvaluatorBuilder(pmml)
			.build();

		Table argumentsTable = new Table(Collections.singletonList(dataField.requireName()), 5);
		argumentsTable.setValues(dataField.requireName(), Arrays.asList(1, 2, 3, 4, 5));

		Table resultsTable = argumentsTable.stream()
			.map(new EvaluatorFunction(evaluator))
			.collect(new TableCollector());

		// The range of averaged values [1, 3.5] falls fully inside the domain of input values
		assertEquals(Arrays.asList(null, 1d, 1.5d, 2.5d, 3.5d), resultsTable.getValues(outputField.requireName()));

		lag
			.setN(3)
			.setAggregate(Lag.Aggregate.SUM);

		resultsTable = argumentsTable.stream()
			.map(new EvaluatorFunction(evaluator))
			.collect(new TableCollector());

		// The range of summed values [1, 9] exceeds the domain of input values
		assertEquals(Arrays.asList(null, 1d, 3d, 6d, 9d), resultsTable.getValues(outputField.requireName()));
	}

	@Test
	public void evaluateError(){
		Error error = new Error();

		Apply condition = new Apply(PMMLFunctions.ISNOTMISSING)
			.addExpressions(new FieldRef("x"));

		Apply apply = new Apply(PMMLFunctions.IF)
			.addExpressions(condition)
			.addExpressions(new FieldRef("x"), error);

		ErrorException exception = assertThrows(ErrorException.class, () -> evaluate(apply, "x", null));

		assertNull(exception.getMessage());
		assertSame(error, exception.getContext());

		assertEquals(1, evaluate(apply, "x", 1));
	}

	static
	InlineTable createInlineTable(List<List<String>> rows, TextIndexNormalization textIndexNormalization){
		return createInlineTable(rows, Arrays.asList(textIndexNormalization.getInField(), textIndexNormalization.getOutField(), textIndexNormalization.getRegexField()));
	}

	static
	InlineTable createInlineTable(List<List<String>> rows, List<String> columns){
		List<Integer> rowKeys = new ArrayList<>();

		for(int i = 0; i < rows.size(); i++){
			rowKeys.add(i + 1);
		}

		com.google.common.collect.Table<Integer, String, String> table = ArrayTable.create(rowKeys, columns);

		for(int i = 0; i < rows.size(); i++){
			List<String> row = rows.get(i);

			for(int j = 0; j < columns.size(); j++){
				String column = columns.get(j);
				String value = row.get(j);

				if(value == null){
					continue;
				}

				table.put(rowKeys.get(i), column, value);
			}
		}

		return InlineTableUtil.format(table);
	}

	static
	private Object evaluate(Expression expression, Object... objects){
		Map<String, ?> arguments = ModelEvaluatorTest.createArguments(objects);

		return evaluate(expression, arguments);
	}

	static
	private Object evaluate(Expression expression, Map<String, ?> arguments){
		VirtualEvaluationContext context = new VirtualEvaluationContext();
		context.declareAll(arguments);

		return evaluate(expression, context);
	}

	static
	private Object evaluate(Expression expression, EvaluationContext context){
		FieldValue result = ExpressionUtil.evaluate(expression, context);

		return FieldValueUtil.getValue(result);
	}

	static
	abstract
	class AbstractLaggableMap<K, V> extends AbstractMap<K, V> implements LaggableMap<K, V> {

		@Override
		public V get(Object key){
			throw new UnsupportedOperationException();
		}

		@Override
		public Set<Map.Entry<K, V>> entrySet(){
			throw new UnsupportedOperationException();
		}
	}

	static
	abstract
	class AbstractAggregableMap<K, V> extends AbstractMap<K, V> implements AggregableMap<K, V> {

		@Override
		public V get(Object key){
			throw new UnsupportedOperationException();
		}

		@Override
		public Set<Map.Entry<K, V>> entrySet(){
			throw new UnsupportedOperationException();
		}
	}
}