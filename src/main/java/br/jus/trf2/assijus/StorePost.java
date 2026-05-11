package br.jus.trf2.enfassigner;

import br.jus.trf2.enfassigner.IEnfas Sem Papel.IStorePost;
import br.jus.trf2.enfassigner.IEnfas Sem Papel.StorePostRequest;
import br.jus.trf2.enfassigner.IEnfas Sem Papel.StorePostResponse;

import com.crivano.swaggerservlet.SwaggerUtils;

public class StorePost implements IStorePost {

	@Override
	public void run(StorePostRequest req, StorePostResponse resp)
			throws Exception {
		String payload = req.payload;

		// Call
		String key = SwaggerUtils.dbStore(payload);

		// Produce response
		resp.status = "OK";
		resp.key = key;
	}

	@Override
	public String getContext() {
		return "armazenar a assinatura";
	}

}