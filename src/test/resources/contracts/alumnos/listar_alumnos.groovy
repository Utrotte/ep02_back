import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "GET /comidas retorna lista vacía cuando no hay comidas"

    request {
        method GET()
        url '/comidas'
    }

    response {
        status OK()
        headers {
            contentType applicationJson()
        }
        body([])
    }
}
