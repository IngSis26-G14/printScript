# PrintScript Linter

El módulo `linter` realiza análisis estático de estilo sobre un AST de PrintScript
ya parseado y ya validado. Responde preguntas como:

- ¿Este identificador respeta la convención de nombres configurada (camelCase o
  snake_case)?
- ¿`println(...)` recibe un identificador o literal directo, en vez de una
  expresión compuesta, cuando esa restricción está activada?

No decide si el código es sintáctica o semánticamente correcto — eso ya pasó en
el parser y en el validator. El linter solo expresa *opiniones de estilo*,
configurables por proyecto, sobre código que ya se sabe que es válido.

## Dónde se ubica en el pipeline

```text
Sequence<Char>
      |
      v
   Lexer  --Token-->  Parser  --Node-->  Validator  --Node-->  Linter  -->  Sequence<Diagnostic>
                                                                  ^
                                                                  |
                                                        Collection<Rule> (config)
```

A diferencia del lexer y el parser, el linter no transforma su entrada — solo
*observa* el AST y reporta hallazgos. Además recibe una segunda entrada que las
etapas anteriores no necesitan: un `Collection<Rule>`, la configuración de lint
del proyecto (por ejemplo, leída desde un archivo JSON por el módulo CLI).

## API pública

```kotlin
interface Linter {
    fun lint(version: String, nodes: Sequence<Node>, rules: Collection<Rule>): Sequence<Diagnostic>
}
```

Dos detalles distinguen este contrato del de `Lexer`/`Parser`:

- **Sin `Outcome`.** `lint` devuelve `Sequence<Diagnostic>` directamente, no
  `Sequence<Outcome<Node, Diagnostic>>`. Un hallazgo de lint no es "en vez de" un
  nodo válido — el nodo ya es válido; el hallazgo es una observación adicional y
  opcional sobre él. No hay nada que distinguir de un "Ok".
- **Nunca corta antes de tiempo.** Un mismo nodo puede producir cero, uno o
  varios diagnósticos (uno por cada regla activa que objete algo), y un
  diagnóstico en un nodo no impide seguir descendiendo a sus hijos. Compará esto
  con el parser, que se detiene en el primer `ParseError` — lintear consiste,
  fundamentalmente, en juntar *todos* los hallazgos en una sola pasada, no en
  fallar rápido.

## El modelo `Rule` (en `common`)

```kotlin
data class Rule(val signature: String, val value: RuleValue)
interface RuleType { val signature: String; val name: String }
interface RuleValue { fun format(): String; fun type(): String }

data class StringRuleValue(val value: String) : RuleValue {  }
data class BooleanRuleValue(val value: Boolean) : RuleValue {  }
data class IntegerRuleValue(val value: Int) : RuleValue {  }
```

Un `Rule` es, a propósito, un dato de configuración sin tipar: una `signature`
(una clave de tipo string, como `"identifier_format"`) y un `value` opaco. Es la
forma natural en la que se deserializa un archivo de config, antes de que nada
adentro del linter sepa qué significa una regla en particular. `RuleType` es la
identidad propia del linter, más rica, para una regla a nivel de código (se usa
para etiquetar diagnósticos, así el lector sabe qué regla los produjo);
`RuleType.signature` es lo que conecta a los dos — es la clave por la que se
busca un `Rule` proveniente de la configuración.

## Reglas como estrategias

Cada regla implementa `AstLintRule.check(node): List<Diagnostic>`. El método
analiza solamente el nodo recibido. `PrintScriptLinter` recorre el AST una sola
vez en preorden y ejecuta todas las reglas configuradas para cada nodo, incluidos
los nodos de bloques y expresiones anidadas. Los diagnósticos conservan el span
del identificador o argumento original.

Se usa un walker pequeño sobre `Node.Composite.children` en lugar del Visitor
compartido: el Visitor devuelve valores de evaluación y exige métodos separados
para hojas y compuestos que estas reglas no necesitan. No se modifica el AST,
el parser ni la interfaz pública Linter.

`RuleFactory` convierte la configuración en estrategias; `RuleBuilder` y
`RuleRegistry` seleccionan las fábricas disponibles según la versión.

- `identifier_format`: acepta `"camel case"` y `"snake case"`.
- `mandatory-variable-or-literal-in-println`: booleano, versiones 1.0 y 1.1.
- `mandatory-variable-or-literal-in-readInput`: booleano, versión 1.1.

Omitir una regla la desactiva; los booleanos false también desactivan sus checks.
Claves desconocidas (incluidas reglas no disponibles en la versión), tipos
incorrectos y formatos desconocidos producen errores de configuración. Antes,
las claves y formatos desconocidos podían ignorarse silenciosamente.

Los argumentos simples permitidos son identificadores y literales numéricos,
string y booleanos; el parser controla qué literales admite cada versión.
Expresiones binarias, llamadas anidadas y expresiones entre paréntesis se rechazan.
Se mantiene la política previa para paréntesis: el parser conserva un
ParenthesizedExpressionNode y no se desenvuelve como argumento directo.

Este módulo no tiene reglas de espacios o saltos de línea. No se agregan reglas
de tokens ni se infiere formato desde el AST. El CLI sigue leyendo el archivo
original sin segmentarlo por punto y coma.
