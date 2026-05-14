import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "POST /comidas crea una comida y retorna el objeto con id"

    request {
        method POST()
        url '/comidas'
        headers {
            contentType applicationJson()
        }
        body([
            nombre: "Pizza Margherita",
            precio: 8990.0
        ])
    }

    response {
        status OK()
        headers {
            contentType applicationJson()
        }
        body([
            id    : $(producer(anyPositiveInt()), consumer(1)),
            nombre: "Pizza Margherita",
            precio: 8990.0
        ])
    }
}
