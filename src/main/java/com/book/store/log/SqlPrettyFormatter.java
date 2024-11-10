package com.book.store.log;


import org.springframework.util.NumberUtils;
import org.springframework.util.StringUtils;

import java.util.*;


public class SqlPrettyFormatter {

    private static final Set<String> BEGIN_CLAUSES = new HashSet<>();
    private static final Set<String> END_CLAUSES = new HashSet<>();
    private static final Set<String> LOGICAL = new HashSet<>();
    private static final Set<String> QUANTIFIERS = new HashSet<>();
    private static final Set<String> DML = new HashSet<>();
    private static final Set<String> MISC = new HashSet<>();
    private static final Set<String> SYMBOLS = new HashSet<>();
    private static final Set<String> ALL_KEYWORDS = new HashSet<>();
    private static final String WHITESPACE = " \n\r\f\t";

    static {
        BEGIN_CLAUSES.add("left");
        BEGIN_CLAUSES.add("right");
        BEGIN_CLAUSES.add("inner");
        BEGIN_CLAUSES.add("outer");
        BEGIN_CLAUSES.add("group");
        BEGIN_CLAUSES.add("order");

        END_CLAUSES.add("where");
        END_CLAUSES.add("set");
        END_CLAUSES.add("having");
        END_CLAUSES.add("from");
        END_CLAUSES.add("by");
        END_CLAUSES.add("join");
        END_CLAUSES.add("into");
        END_CLAUSES.add("union");

        LOGICAL.add("and");
        LOGICAL.add("or");
        LOGICAL.add("when");
        LOGICAL.add("else");
        LOGICAL.add("end");

        QUANTIFIERS.add("in");
        QUANTIFIERS.add("all");
        QUANTIFIERS.add("exists");
        QUANTIFIERS.add("some");
        QUANTIFIERS.add("any");

        DML.add("insert");
        DML.add("update");
        DML.add("delete");

        MISC.add("select");
        MISC.add("on");

        ALL_KEYWORDS.addAll(BEGIN_CLAUSES);
        ALL_KEYWORDS.addAll(END_CLAUSES);
        ALL_KEYWORDS.addAll(LOGICAL);
        ALL_KEYWORDS.addAll(DML);
        ALL_KEYWORDS.addAll(MISC);
        ALL_KEYWORDS.add("value");
        ALL_KEYWORDS.add("values");
        ALL_KEYWORDS.add("as");
        ALL_KEYWORDS.add("limit");
        ALL_KEYWORDS.add("is");
        ALL_KEYWORDS.add("not");
        ALL_KEYWORDS.add("null");
        ALL_KEYWORDS.add("escape");
        ALL_KEYWORDS.add("between");
        ALL_KEYWORDS.add("asc");
        ALL_KEYWORDS.add("desc");
        ALL_KEYWORDS.add("all");
        ALL_KEYWORDS.add("like");
        ALL_KEYWORDS.add("show");
        ALL_KEYWORDS.add("for");
        ALL_KEYWORDS.add("grant");
        ALL_KEYWORDS.add("key");
        ALL_KEYWORDS.add("foreign");
        ALL_KEYWORDS.add("index");
        ALL_KEYWORDS.add("table");
        ALL_KEYWORDS.add("tables");
        ALL_KEYWORDS.add("database");
        ALL_KEYWORDS.add("databases");
        ALL_KEYWORDS.add("create");
        ALL_KEYWORDS.add("drop");
        ALL_KEYWORDS.add("if");
        ALL_KEYWORDS.add("exists");
        ALL_KEYWORDS.add("privileges");
        ALL_KEYWORDS.add("flush");
        ALL_KEYWORDS.add("user");
        ALL_KEYWORDS.add("alter");


        SYMBOLS.add("=");
        SYMBOLS.add("!=");
        SYMBOLS.add(">");
        SYMBOLS.add(">=");
        SYMBOLS.add("<");
        SYMBOLS.add("<=");
        SYMBOLS.add("<>");
        SYMBOLS.add("<=>");
    }

    private static final String INDENT_STRING = "    ";
    private static final String INITIAL = System.lineSeparator() + INDENT_STRING;

    public String format(String source) {
        return new FormatProcess(source).perform();
    }

    private static class FormatProcess {
        private final boolean upperCaseKeyword = true;
        private final boolean singleLineSelectFields = true;


        boolean prevTokenWhiteSpace;

        boolean field = false;
        boolean symbol = false;
        boolean keyword = false;
        boolean notKeyword = false;
        boolean afterComma = false;
        boolean whitespace = false;
        boolean constant = false;
        boolean afterWhiteSpace = false;
        boolean afterWhereOrLogicalOrBy = false;
        boolean afterSymbol = false;
        boolean afterAs = false;

        boolean beginLine = true;
        boolean afterBeginBeforeEnd;
        boolean afterByOrSetOrFromOrSelect;
        boolean afterOn;
        boolean afterBetween;
        boolean afterInsert;
        boolean afterSelect;
        int inFunction;
        int parensSinceSelect;
        private final LinkedList<Integer> parenCounts = new LinkedList<>();
        private final LinkedList<Boolean> afterByOrFromOrSelects = new LinkedList<>();

        int indent = 1;

        StringBuilder result = new StringBuilder();
        StringTokenizer tokens;
        String lastToken;
        String lastKeyword;
        String token;
        String lcToken;
        private final String fieldStyle = "\033[035m";
        private final String keywordStyle = "\033[1m";
        private final String constantStyle = "\033[036m";
        private static final String NO_STYLE = "\033[0m";
        private static final char DOC = '.';
        private static final char WHITESPACE = ' ';

        public FormatProcess(String sql) {
            tokens = new StringTokenizer(
                    sql,
                    "()+*/-=<>'`\"[]," + SqlPrettyFormatter.WHITESPACE,
                    true
            );
        }

        public String perform() {

            result.append(INITIAL);

            while (tokens.hasMoreTokens()) {
                token = tokens.nextToken();
                lcToken = token.toLowerCase(Locale.ROOT);

                keyword = !notKeyword && ALL_KEYWORDS.contains(lcToken);
                symbol = SYMBOLS.contains(token);
                boolean logical = LOGICAL.contains(lcToken);

                whitespace = isWhitespace(token);
                constant = !keyword && !symbol && !whitespace && (isQuote(token)
                        || "true".equals(token)
                        || "false".equals(token)
                        || isNumber(token));
                field = isField();

                switch (token) {
                    case "'": {
                        String t;
                        do {
                            t = tokens.nextToken();
                            token += t;
                        }
                        // cannot handle single quotes
                        while (!"'".equals(t) && tokens.hasMoreTokens());
                        break;
                    }
                    case "\"": {
                        String t;
                        do {
                            t = tokens.nextToken();
                            token += t;
                        }
                        while (!"\"".equals(t) && tokens.hasMoreTokens());
                        break;
                    }
                    // SQL Server uses "[" and "]" to escape reserved words
                    // see SQLServerDialect.openQuote and SQLServerDialect.closeQuote
                    case "[": {
                        String t;
                        do {
                            t = tokens.nextToken();
                            token += t;
                        }
                        while (!"]".equals(t) && tokens.hasMoreTokens());
                        break;
                    }
                }


                if (afterByOrSetOrFromOrSelect && ",".equals(token)) {
                    commaAfterByOrFromOrSelect();
                } else if (afterOn && ",".equals(token)) {
                    commaAfterOn();
                } else if ("(".equals(token)) {
                    openParen();
                } else if (")".equals(token)) {
                    closeParen();
                } else if (keyword && BEGIN_CLAUSES.contains(lcToken)) {
                    beginNewClause();
                } else if (keyword && END_CLAUSES.contains(lcToken)) {
                    endNewClause();
                } else if ("select".equals(lcToken)) {
                    select();
                } else if (DML.contains(lcToken)) {
                    updateOrInsertOrDelete();
                } else if ("values".equals(lcToken)) {
                    values();
                } else if ("on".equals(lcToken)) {
                    on();
                } else if (afterBetween && lcToken.equals("and")) {
                    misc();
                    afterBetween = false;
                } else if (logical) {
                    logical();
                } else if (whitespace) {
                    white();
                } else {
                    misc();
                }

                if (!whitespace) {
                    lastToken = lcToken;
                    prevTokenWhiteSpace = false;
                    afterWhereOrLogicalOrBy = "where".equals(lcToken) || logical || "by".equals(lcToken);
                    afterAs = "as".equals(lcToken);
                }

                if (keyword) {
                    lastKeyword = lcToken;
                }

                afterComma = ",".equals(token) || (afterComma && whitespace);
                notKeyword = "`".equals(token);
                afterWhiteSpace = whitespace;
                afterSymbol = symbol;

            }
            return result.toString();
        }

        private boolean isField() {
            String docStr = String.valueOf(DOC);
            boolean notEndWithDoc = !token.endsWith(docStr);
            boolean possibleLastKeyword = !"from".equals(lastKeyword) && !"join".equals(lastKeyword);

            return StringUtils.hasText(token) && !constant && !symbol && !keyword && !whitespace && possibleLastKeyword && (
                    ("`".equals(token) && !field)
                            || notEndWithDoc && (afterComma || afterWhiteSpace) && (afterWhereOrLogicalOrBy || afterOn || afterSelect) && !afterAs
                            || (token.contains(docStr) && token.length() > token.indexOf(DOC) + 1)
                            || (!"`".equals(token) && field)
            );

        }

        private void commaAfterOn() {
            out();
            indent--;
            newline();
            afterOn = false;
            afterByOrSetOrFromOrSelect = true;
        }

        private void commaAfterByOrFromOrSelect() {
            out();
            if (!(afterSelect && singleLineSelectFields)) {
                newline();
            }
        }

        private void logical() {
            if ("end".equals(lcToken)) {
                indent--;
            }
            newline();
            out();
            beginLine = false;
        }

        private void on() {
            indent++;
            afterOn = true;
            newline();
            out();
            beginLine = false;
        }

        private void misc() {
            if (field && !"`".equals(token)) {
                int docIndex = token.indexOf(DOC);
                if (docIndex > -1) {
                    String fieldStr = token.substring(docIndex + 1);
                    token = token.substring(0, docIndex + 1) + fieldStyle + fieldStr + NO_STYLE;
                } else if (token.startsWith("!")) {
                    String fieldStr = token.substring(1);
                    token = token.charAt(0) + fieldStyle + fieldStr + NO_STYLE;
                } else {
                    token = fieldStyle + token + NO_STYLE;
                }

            }

            if (constant) {
                token = constantStyle + token + NO_STYLE;
            }

            if (!afterWhiteSpace && (afterSymbol || symbol || SYMBOLS.contains(lastToken))) {
                token = WHITESPACE + token;
            }

            out();
            if ("between".equals(lcToken)) {
                afterBetween = true;
            }
            if (afterInsert) {
                newline();
                afterInsert = false;
            } else {
                beginLine = false;
                if ("case".equals(lcToken)) {
                    indent++;
                }
            }
        }

        private static boolean isQuote(String token) {
            boolean singleStart = token.startsWith("'");
            boolean doubleStart = !singleStart && token.startsWith("\"");

            boolean singleQuote = singleStart && token.endsWith("'");
            boolean doubleQuote = doubleStart && token.endsWith("\"");

            return singleQuote || doubleQuote;
        }

        private static boolean isNumber(String token) {
            try {
                NumberUtils.parseNumber(token, Double.class);
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        private void white() {
            if (prevTokenWhiteSpace) {
                return;
            }

            if (!beginLine) {
                result.append(" ");
            }

            prevTokenWhiteSpace = true;
        }

        private void updateOrInsertOrDelete() {
            out();
            indent++;
            beginLine = false;
            if ("update".equals(lcToken)) {
                newline();
            }
            if ("insert".equals(lcToken)) {
                afterInsert = true;
            }
        }

        private void select() {
            out();
            indent++;
            newline();
            parenCounts.addLast(parensSinceSelect);
            afterByOrFromOrSelects.addLast(afterByOrSetOrFromOrSelect);
            parensSinceSelect = 0;
            afterByOrSetOrFromOrSelect = true;
            afterSelect = true;
        }

        private void out() {

            if (upperCaseKeyword && keyword) {
                result.append(keywordStyle)
                        .append(token.toUpperCase())
                        .append(NO_STYLE);
            } else {
                result.append(token);
            }
        }

        private void endNewClause() {
            if (!afterBeginBeforeEnd) {
                indent--;
                if (afterOn) {
                    indent--;
                    afterOn = false;
                }
                newline();
            }
            out();
            if (!"union".equals(lcToken)) {
                indent++;
            }
            newline();
            afterBeginBeforeEnd = false;
            afterByOrSetOrFromOrSelect = "by".equals(lcToken)
                    || "set".equals(lcToken)
                    || "from".equals(lcToken);
            afterSelect = afterByOrSetOrFromOrSelect;
        }

        private void beginNewClause() {
            if (!afterBeginBeforeEnd) {
                if (afterOn) {
                    indent--;
                    afterOn = false;
                }
                indent--;
                newline();
            }
            out();
            beginLine = false;
            afterBeginBeforeEnd = true;
        }

        private void values() {
            indent--;
            newline();
            out();
            indent++;
            newline();
        }

        private void closeParen() {
            parensSinceSelect--;
            if (parensSinceSelect < 0) {
                indent--;
                parensSinceSelect = parenCounts.removeLast();
                afterByOrSetOrFromOrSelect = afterByOrFromOrSelects.removeLast();
            }
            if (inFunction > 0) {
                inFunction--;
            } else {
                if (!afterByOrSetOrFromOrSelect) {
                    indent--;
                    newline();
                }
            }
            out();
            beginLine = false;
        }

        private void openParen() {
            if (isFunctionName(lastToken) || inFunction > 0) {
                inFunction++;
            }
            beginLine = false;
            if (inFunction > 0) {
                out();
            } else {
                out();
                if (!afterByOrSetOrFromOrSelect) {
                    indent++;
                    newline();
                    beginLine = true;
                }
            }
            parensSinceSelect++;
        }

        private static boolean isFunctionName(String tok) {
            if (tok == null || tok.length() == 0) {
                return false;
            }

            final char begin = tok.charAt(0);
            final boolean isIdentifier = Character.isJavaIdentifierStart(begin) || '"' == begin;
            return isIdentifier &&
                    !LOGICAL.contains(tok) &&
                    !END_CLAUSES.contains(tok) &&
                    !QUANTIFIERS.contains(tok) &&
                    !DML.contains(tok) &&
                    !MISC.contains(tok);
        }

        private static boolean isWhitespace(String token) {
            return SqlPrettyFormatter.WHITESPACE.contains(token);
        }

        private void newline() {
            result.append(System.lineSeparator());
            for (int i = 0; i < indent; i++) {
                result.append(INDENT_STRING);
            }
            beginLine = true;
        }
    }
}
