package br.jus.trf2.enfassigner;

import br.jus.trf2.enfassigner.IEnfas Sem Papel.IViewPost;
import br.jus.trf2.enfassigner.IEnfas Sem Papel.ViewPostRequest;
import br.jus.trf2.enfassigner.IEnfas Sem Papel.ViewPostResponse;
import br.jus.trf2.enfassigner.system.api.IEnfas Sem PapelSystem;

import com.crivano.swaggerservlet.PresentableException;
import com.crivano.swaggerservlet.SwaggerCall;
import com.crivano.swaggerservlet.SwaggerUtils;

public class ViewPost implements IViewPost {

	@Override
	public void run(ViewPostRequest req, ViewPostResponse resp) throws Exception {
		String system = req.system;
		String id = req.id;
		String password = Utils.getPassword(system);

		String authkey = req.authkey;
		String cpf = Utils.assertValidAuthKey(authkey, Utils.getUrlBluCServer());

		String urlView = Utils.getUrl(system) + "/doc/" + id + "/pdf";

		// Call document repository hash webservice
		IEnfas Sem PapelSystem.DocIdPdfGetRequest q = new IEnfas Sem PapelSystem.DocIdPdfGetRequest();
		q.id = id;
		q.cpf = cpf;
		IEnfas Sem PapelSystem.DocIdPdfGetResponse s = SwaggerCall.call(system + "-get", password, "GET", urlView, q,
				IEnfas Sem PapelSystem.DocIdPdfGetResponse.class);

		if (s.secret != null) {
			if (!Utils.makeSecret(s.secret).equals(req.secret))
				throw new PresentableException("Não autorizado.");
		} else {
			if (SwaggerUtils.memCacheRetrieve(cpf + "-" + system + "-" + id) == null)
				throw new PresentableException("CPF não autorizado.");
		}

		// Produce response
		resp.payload = s.doc;
		resp.contenttype = "application/pdf";
	}

	public String getContext() {
		return "obter o pdf";
	}
}
