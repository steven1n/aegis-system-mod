package mil.usn.asm.gen

import com.squareup.kotlinpoet.AnnotationSpec
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import java.io.File


/**
 * Generates [mil.usn.asm.vector.Vec3IRange], a half-open range over [mil.usn.asm.vector.Vec3I]
 * lattice points: `[start, endInclusive)` on each axis.
 *
 * Note: the original decompiled mod had a `contains()` whose boolean logic was inverted
 * (confirmed via bytecode inspection: it returned `true` when the point was OUT of range).
 * This generator produces the corrected logic.
 */
object Vec3IRangeGen {
    private val vec3IRange = ClassName("mil.usn.asm.vector", "Vec3IRange")
    private val iterableOfVec3I = ClassName("kotlin.collections", "Iterable").parameterizedBy(vec3I)
    private val iteratorOfVec3I = ClassName("kotlin.collections", "Iterator").parameterizedBy(vec3I)

    fun generates(base: File) {
        generateVec3IRange().writeTo(base)
    }

    private fun generateVec3IRange(): FileSpec {
        return FileSpec.builder(vec3IRange.packageName, vec3IRange.simpleName + "Gen")
            .addAnnotation(
                AnnotationSpec.builder(Suppress::class)
                    .addMember("%S", "RemoveRedundantQualifierName")
                    .addMember("%S", "unused")
                    .build()
            )
            .addType(
                TypeSpec.classBuilder(vec3IRange)
                    .addSuperinterface(iterableOfVec3I)
                    .addKdoc("Half-open range over [%T] lattice points: [start, endInclusive) on each axis.\n", vec3I)
                    .addKdoc("@author anatawa12 (rewritten: original contains() logic was inverted, fixed here)")
                    .primaryConstructor(
                        FunSpec.constructorBuilder()
                            .addParameter("start", vec3I)
                            .addParameter("endInclusive", vec3I)
                            .build()
                    )
                    .addProperty(field("start", vec3I))
                    .addProperty(field("endInclusive", vec3I))
                    .addFunction(containsFunction())
                    .addFunction(isEmptyFunction())
                    .addFunction(iteratorFunction())
                    .addFunction(
                        FunSpec.builder("toString")
                            .addModifiers(KModifier.OVERRIDE)
                            .returns(string)
                            .addStatement("return %P", "Vec3IRange(\$start..\$endInclusive)")
                            .build()
                    )
                    .build()
            )
            .addFunction(rangeToFunction())
            .indent("    ")
            .build()
    }

    private fun field(name: String, type: TypeName) = PropertySpec.builder(name, type)
        .addAnnotation(JvmField::class)
        .initializer(name)
        .build()

    /**
     * Corrected contains(): true iff [value] lies strictly within [start, endInclusive)
     * on every axis. The original decompiled logic returned true when OUT of range;
     * this is the fixed, semantically-correct version.
     */
    private fun containsFunction() = FunSpec.builder("contains")
        .addModifiers(KModifier.OPERATOR)
        .addParameter("value", vec3I)
        .returns(boolean)
        .addStatement(
            "return value.x >= start.x && value.x < endInclusive.x && \n" +
                    "        value.y >= start.y && value.y < endInclusive.y && \n" +
                    "        value.z >= start.z && value.z < endInclusive.z"
        )
        .build()

    private fun isEmptyFunction() = FunSpec.builder("isEmpty")
        .returns(boolean)
        .addStatement(
            "return start.x >= endInclusive.x || start.y >= endInclusive.y || start.z >= endInclusive.z"
        )
        .build()

    private fun iteratorFunction() = FunSpec.builder("iterator")
        .addModifiers(KModifier.OVERRIDE)
        .returns(iteratorOfVec3I)
        .beginControlFlow("return iterator")
        .addStatement("if (isEmpty()) return@iterator")
        .beginControlFlow("for (x in start.x until endInclusive.x)")
        .beginControlFlow("for (y in start.y until endInclusive.y)")
        .beginControlFlow("for (z in start.z until endInclusive.z)")
        .addStatement("yield(%T(x, y, z))", vec3I)
        .endControlFlow()
        .endControlFlow()
        .endControlFlow()
        .endControlFlow()
        .build()

    private fun rangeToFunction() = FunSpec.builder("rangeTo")
        .addModifiers(KModifier.OPERATOR)
        .receiver(vec3I)
        .addParameter("other", vec3I)
        .returns(vec3IRange)
        .addStatement("return %T(this, other)", vec3IRange)
        .build()
}
