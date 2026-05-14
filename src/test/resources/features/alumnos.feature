Feature: Gestion de comidas
  Como usuario del sistema
  Quiero gestionar comidas mediante la API REST
  Para mantener el menu actualizado

  Background:
    Given la aplicacion esta en ejecucion

  Scenario: Listar comidas cuando no hay ninguna
    When consulto la lista de comidas
    Then la respuesta tiene codigo 200
    And la lista de comidas esta vacia

  Scenario: Crear una comida exitosamente
    When creo una comida con nombre "Pizza Margherita" y precio 8990.0
    Then la respuesta tiene codigo 200
    And la comida retornada tiene nombre "Pizza Margherita" y precio 8990.0

  Scenario: Listar comidas despues de crear una
    Given existe una comida con nombre "Hamburguesa" y precio 6990.0
    When consulto la lista de comidas
    Then la respuesta tiene codigo 200
    And la lista contiene al menos 1 comida

  Scenario: Actualizar una comida existente
    Given existe una comida con nombre "Sushi Roll" y precio 12990.0
    When actualizo la comida con nombre "Sushi Roll" y precio 14990.0
    Then la respuesta tiene codigo 200
    And la comida retornada tiene nombre "Sushi Roll" y precio 14990.0

  Scenario: Eliminar una comida existente
    Given existe una comida con nombre "Empanadas" y precio 3990.0
    When elimino la comida creada
    Then la respuesta tiene codigo 200

  Scenario: Exportar comidas a CSV
    Given existe una comida con nombre "Tacos" y precio 5990.0
    When exporto las comidas a CSV
    Then la respuesta tiene codigo 200
    And el CSV contiene "Tacos,5990.0"

  Scenario: Importar comidas desde CSV
    When importo el CSV "Ceviche,11990.0\nEnsalada,7490.0"
    Then la respuesta tiene codigo 200
