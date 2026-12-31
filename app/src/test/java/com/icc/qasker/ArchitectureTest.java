package com.icc.qasker;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.type;
import static com.tngtech.archunit.core.domain.properties.CanBeAnnotated.Predicates.annotatedWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.icc.qasker.util.HashUtil;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import jakarta.persistence.Entity;
import java.util.List;

/** 패키지 사이의 규칙을 지킨다. 규칙을 바꿀 때는 여기부터 고친다. */
@AnalyzeClasses(packages = "com.icc.qasker", importOptions = DoNotIncludeTests.class)
class ArchitectureTest {

  /** 요청은 inbound, 유스케이스, 서비스 순서로만 내려간다. */
  @ArchTest
  static void layers(JavaClasses importedClasses) {
    layeredArchitecture()
        .consideringOnlyDependenciesInLayers()
        .layer("Inbound")
        .definedBy("com.icc.qasker.inbound..")
        .layer("UseCase")
        .definedBy("com.icc.qasker.domain.*.usecase..")
        .layer("Service")
        .definedBy("com.icc.qasker.domain.*.application..")
        .layer("Repository")
        .definedBy("com.icc.qasker.domain.*.repository..")
        .layer("Model")
        .definedBy(
            "com.icc.qasker.domain.*.model..",
            "com.icc.qasker.domain.*.exception..",
            "com.icc.qasker.domain.common..")
        .layer("Outbound")
        .definedBy("com.icc.qasker.outbound..")
        .layer("Config")
        .definedBy("com.icc.qasker.config..")
        .whereLayer("Inbound")
        .mayOnlyBeAccessedByLayers("Config")
        .whereLayer("UseCase")
        .mayOnlyBeAccessedByLayers("Inbound", "Config")
        .whereLayer("Service")
        .mayOnlyBeAccessedByLayers("UseCase", "Outbound", "Config")
        .whereLayer("Repository")
        .mayOnlyBeAccessedByLayers("Service")
        .whereLayer("Outbound")
        .mayOnlyBeAccessedByLayers("Service")
        .whereLayer("Inbound")
        .mayOnlyAccessLayers("UseCase", "Model", "Config")
        .whereLayer("UseCase")
        .mayOnlyAccessLayers("Service", "Model")
        .check(importedClasses);
  }

  /** 도메인 아래에는 usecase, application, model, repository, exception 만 둔다. */
  @ArchTest
  static void domainHasFivePackages(JavaClasses importedClasses) {
    classes()
        .that()
        .resideInAPackage("com.icc.qasker.domain..")
        .should()
        .resideInAnyPackage(
            "com.icc.qasker.domain.*.usecase..",
            "com.icc.qasker.domain.*.application..",
            "com.icc.qasker.domain.*.model..",
            "com.icc.qasker.domain.*.repository..",
            "com.icc.qasker.domain.*.exception..",
            "com.icc.qasker.domain.common..")
        .check(importedClasses);
  }

  /** 상태 코드는 GlobalExceptionHandler 가, 쿠키, 업로드 파일, 로그인 연결, 공개 ID 변환은 inbound 가 맡는다. */
  @ArchTest
  static void domainDoesNotKnowWeb(JavaClasses importedClasses) {
    noClasses()
        .that()
        .resideInAPackage("com.icc.qasker.domain..")
        .should()
        .dependOnClassesThat(
            resideInAnyPackage(
                    "org.springframework.web..",
                    "org.springframework.http..",
                    "org.springframework.security..",
                    "jakarta.servlet..")
                .or(type(HashUtil.class)))
        .check(importedClasses);
  }

  /** inbound 는 엔티티가 아니라 유스케이스의 Output 을 응답으로 바꾼다. */
  @ArchTest
  static void inboundDoesNotKnowEntities(JavaClasses importedClasses) {
    layeredArchitecture()
        .consideringOnlyDependenciesInLayers()
        .layer("Inbound")
        .definedBy("com.icc.qasker.inbound..")
        .layer("Entity")
        .definedBy(annotatedWith(Entity.class))
        .whereLayer("Entity")
        .mayNotBeAccessedByAnyLayer()
        .check(importedClasses);
  }

  /** 문제를 만드는 쪽이 문제집을 알고, 그 반대는 모른다. */
  @ArchTest
  static void quizsetDoesNotKnowQuizmake(JavaClasses importedClasses) {
    layeredArchitecture()
        .consideringOnlyDependenciesInLayers()
        .layer("QuizMake")
        .definedBy("com.icc.qasker.domain.quizmake..")
        .layer("QuizSet")
        .definedBy("com.icc.qasker.domain.quizset..")
        .whereLayer("QuizMake")
        .mayNotBeAccessedByAnyLayer()
        .check(importedClasses);
  }

  /** 유스케이스의 진입점은 invoke 하나다. */
  @ArchTest
  static void usecasesHaveSingleEntryPoint(JavaClasses importedClasses) {
    classes()
        .that()
        .resideInAPackage("com.icc.qasker.domain.*.usecase..")
        .and()
        .haveSimpleNameEndingWith("UseCase")
        .should(haveOnlyInvokeAsPublicMethod())
        .check(importedClasses);
  }

  private static ArchCondition<JavaClass> haveOnlyInvokeAsPublicMethod() {
    return new ArchCondition<>("have only invoke as public method") {
      @Override
      public void check(JavaClass useCase, ConditionEvents events) {
        List<String> entryPoints =
            useCase.getMethods().stream()
                .filter(method -> method.getModifiers().contains(JavaModifier.PUBLIC))
                .map(JavaMethod::getName)
                .toList();
        if (!entryPoints.equals(List.of("invoke"))) {
          events.add(
              SimpleConditionEvent.violated(
                  useCase, useCase.getName() + " 의 public 메서드: " + entryPoints));
        }
      }
    };
  }
}
