###############
# DIRECTORIES #
###############
BASEDIR           = $(shell pwd)
JFlex_DIR         = ${BASEDIR}/jflex
CUP_DIR           = ${BASEDIR}/cup
SRC_DIR           = ${BASEDIR}/src
BIN_DIR           = ${BASEDIR}/bin
INPUT_DIR         = ${BASEDIR}/input
OUTPUT_DIR        = ${BASEDIR}/output
EXTERNAL_JARS_DIR = ${BASEDIR}/external_jars
MANIFEST_DIR      = ${BASEDIR}/manifest

#########
# FILES #
#########
JFlex_GENERATED_FILE      = ${SRC_DIR}/Lexer.java
CUP_GENERATED_FILES       = ${SRC_DIR}/Parser.java ${SRC_DIR}/TokenNames.java
JFlex_CUP_GENERATED_FILES = ${JFlex_GENERATED_FILE} ${CUP_GENERATED_FILES}
SRC_FILES                 = ${SRC_DIR}/*.java ${SRC_DIR}/ast/*.java ${SRC_DIR}/types/*.java ${SRC_DIR}/symboltable/*.java ${SRC_DIR}/ir/*.java ${SRC_DIR}/temp/*.java
# Analysis compiles into ANALYZER only after Amit's VarId and Lev's CFG/engine APIs exist.
ifneq ($(wildcard ${SRC_DIR}/ir/VarId.java),)
ifneq ($(wildcard ${SRC_DIR}/cfg/ControlFlowGraph.java),)
ifneq ($(wildcard ${SRC_DIR}/dfa/DataflowAnalysis.java),)
SRC_FILES += ${SRC_DIR}/dfa/*.java ${SRC_DIR}/cfg/*.java
endif
endif
endif
EXTERNAL_JAR_FILES        = ${EXTERNAL_JARS_DIR}/java-cup-11b-runtime.jar
MANIFEST_FILE             = ${MANIFEST_DIR}/MANIFEST.MF

########################
# DEFINITIONS :: JFlex #
########################
ifeq ($(OS),Windows_NT)
JFlex_CPSEP = ;
JFlex_PROGRAM  = java -cp "${EXTERNAL_JARS_DIR}/jflex-1.9.1.jar$(JFlex_CPSEP)$(EXTERNAL_JARS_DIR)/java-cup-11b-runtime.jar" jflex.Main
else
JFlex_PROGRAM  = jflex
endif
JFlex_FLAGS    = -q
JFlex_DEST_DIR = ${SRC_DIR}
JFlex_FILE     = ${JFlex_DIR}/LEX_FILE.lex

######################
# DEFINITIONS :: CUP #
######################
CUP_PROGRAM                    = java -jar ${EXTERNAL_JARS_DIR}/java-cup-11b.jar
CUP_FILE                       = ${CUP_DIR}/CUP_FILE.cup
CUP_GENERATED_PARSER_NAME      = Parser
CUP_GENERATED_SYMBOLS_FILENAME = TokenNames

CUP_FLAGS =                                \
-nowarn                                    \
-parser  ${CUP_GENERATED_PARSER_NAME}      \
-symbols ${CUP_GENERATED_SYMBOLS_FILENAME}

INPUT    = ${INPUT_DIR}/Input.txt
OUTPUT   = ${OUTPUT_DIR}/Output.txt

##########
# TARGET #
##########
all:
	-clear
	rm -rf ANALYZER
	rm -rf ${JFlex_CUP_GENERATED_FILES} ${BIN_DIR}/*.class ${BIN_DIR}/*/*.class
	$(JFlex_PROGRAM) ${JFlex_FLAGS} -d ${JFlex_DEST_DIR} ${JFlex_FILE}
	$(CUP_PROGRAM) ${CUP_FLAGS} -destdir ${SRC_DIR} ${CUP_FILE}
	mkdir -p ${BIN_DIR}
	javac -cp ${EXTERNAL_JAR_FILES} -d ${BIN_DIR} ${SRC_FILES}
	jar cfm ANALYZER ${MANIFEST_FILE} -C ${BIN_DIR} .

compile: all
	java -jar ANALYZER ${INPUT} ${OUTPUT}
