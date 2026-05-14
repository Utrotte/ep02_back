import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "GET /comidas/export retorna CSV con las comidas"

    request {
        method GET()
        url '/comidas/export'
    }

    response {
        status OK()
        body("")
    }
}
