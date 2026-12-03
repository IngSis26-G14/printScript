package interpreter.internal.table

import common.model.node.BooleanLiteralNode
import common.model.node.BooleanTypeNode
import common.model.node.ConstDeclarationStatementNode
import common.model.node.DivideNode
import common.model.node.LetDeclarationStatementNode
import common.model.node.MinusNode
import common.model.node.MultiplyNode
import common.model.node.NumberLiteralNode
import common.model.node.NumberTypeNode
import common.model.node.PlusNode
import common.model.node.StringTypeNode
import common.model.value.operation.AddFloatOperation
import common.model.value.operation.AddIntegerOperation
import common.model.value.operation.AddMixedNumericOperation
import common.model.value.operation.AddStringCoercionOperation
import common.model.value.operation.AddStringOperation
import common.model.value.operation.DivideFloatOperation
import common.model.value.operation.DivideMixedNumericOperation
import common.model.value.operation.MultiplyFloatOperation
import common.model.value.operation.MultiplyIntegerOperation
import common.model.value.operation.MultiplyMixedNumericOperation
import common.model.value.operation.NegateFloatOperation
import common.model.value.operation.NegateIntegerOperation
import common.model.value.operation.PositiveFloatOperation
import common.model.value.operation.PositiveIntegerOperation
import common.model.value.operation.SubtractFloatOperation
import common.model.value.operation.SubtractIntegerOperation
import common.model.value.operation.SubtractMixedNumericOperation
import common.model.value.transformer.BooleanValueTransformer
import common.model.value.transformer.FloatValueTransformer
import common.model.value.transformer.IntegerValueTransformer
import common.model.value.transformer.StringValueTransformer
import common.model.value.type.BooleanValueType
import common.model.value.type.NumberValueType
import common.model.value.type.StringValueType
import interpreter.internal.model.expression.BinaryOperationExpression
import interpreter.internal.model.expression.Expression
import interpreter.internal.model.expression.IdentifierExpression
import interpreter.internal.model.expression.LiteralExpression
import interpreter.internal.model.expression.ParenthesizedExpression
import interpreter.internal.model.expression.ReadEnvExpression
import interpreter.internal.model.expression.ReadInputExpression
import interpreter.internal.model.expression.StringLiteralExpression
import interpreter.internal.model.expression.UnaryOperationExpression
import interpreter.internal.model.operation.ExactDivideIntegerOperation
import interpreter.internal.model.statement.AssignStatement
import interpreter.internal.model.statement.BlockStatement
import interpreter.internal.model.statement.DeclarationStatement
import interpreter.internal.model.statement.IfStatement
import interpreter.internal.model.statement.PrintlnStatement
import interpreter.internal.model.statement.Statement
import interpreter.internal.model.transformer.FiniteValueTransformer
import interpreter.internal.model.transformer.TrimmedValueTransformer

internal object PrintScriptV10 : InterpreterTable {
    override val statements: Collection<Statement> = listOf(
        AssignStatement(),
        DeclarationStatement(
            LetDeclarationStatementNode,
            mapOf(
                NumberTypeNode to NumberValueType,
                StringTypeNode to StringValueType,
            ),
            isMutable = true,
        ),
        PrintlnStatement(),
    )

    override val expressions: Collection<Expression> = listOf(
        BinaryOperationExpression(
            mapOf(
                PlusNode to listOf(
                    AddIntegerOperation,
                    AddFloatOperation,
                    AddMixedNumericOperation,
                    AddStringOperation,
                    AddStringCoercionOperation,
                ),
                MinusNode to listOf(
                    SubtractIntegerOperation,
                    SubtractFloatOperation,
                    SubtractMixedNumericOperation,
                ),
                MultiplyNode to listOf(
                    MultiplyIntegerOperation,
                    MultiplyFloatOperation,
                    MultiplyMixedNumericOperation,
                ),
                DivideNode to listOf(
                    ExactDivideIntegerOperation,
                    DivideFloatOperation,
                    DivideMixedNumericOperation,
                ),
            ),
        ),
        IdentifierExpression(),
        LiteralExpression(NumberLiteralNode),
        ParenthesizedExpression(),
        StringLiteralExpression(),
        UnaryOperationExpression(
            mapOf(
                MinusNode to listOf(NegateIntegerOperation, NegateFloatOperation),
                PlusNode to listOf(PositiveIntegerOperation, PositiveFloatOperation),
            ),
        ),
    )
}

internal object PrintScriptV11 : InterpreterTable {
    private val declarationTypes = mapOf(
        BooleanTypeNode to BooleanValueType,
        NumberTypeNode to NumberValueType,
        StringTypeNode to StringValueType,
    )

    private val readTransformers = mapOf(
        StringValueType to listOf(StringValueTransformer),
        NumberValueType to listOf(
            TrimmedValueTransformer(IntegerValueTransformer),
            TrimmedValueTransformer(FiniteValueTransformer(FloatValueTransformer)),
        ),
        BooleanValueType to listOf(TrimmedValueTransformer(BooleanValueTransformer)),
    )

    override val statements: Collection<Statement> = listOf(
        AssignStatement(),
        BlockStatement(),
        DeclarationStatement(ConstDeclarationStatementNode, declarationTypes, isMutable = false),
        IfStatement(),
        DeclarationStatement(LetDeclarationStatementNode, declarationTypes, isMutable = true),
        PrintlnStatement(),
    )

    override val expressions: Collection<Expression> = PrintScriptV10.expressions + listOf(
        LiteralExpression(BooleanLiteralNode),
        ReadEnvExpression(readTransformers),
        ReadInputExpression(readTransformers),
    )
}
