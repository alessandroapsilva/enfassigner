package br.jus.trf2.enfassigner;

import java.util.Date;

import br.jus.trf2.enfassigner.IEnfas Sem Papel.IVerifyPost;
import br.jus.trf2.enfassigner.IEnfas Sem Papel.VerifyPostRequest;
import br.jus.trf2.enfassigner.IEnfas Sem Papel.VerifyPostResponse;
import br.jus.trf2.enfassigner.system.api.IEnfas Sem PapelSystem;

import com.crivano.blucservice.api.IBlueCrystal;
import com.crivano.swaggerservlet.SwaggerCall;
import com.crivano.swaggerservlet.SwaggerUtils;

public class VerifyPost implements IVerifyPost {

	@Override
	public void run(VerifyPostRequest req, VerifyPostResponse resp)
			throws Exception {
		String urlHash = Utils.getUrl(req.system) + "/doc/" + req.id + "/hash";

		// Call document repository hash webservice
		IEnfas Sem PapelSystem.DocIdHashGetRequest systemreq = new IEnfas Sem PapelSystem.DocIdHashGetRequest();
		IEnfas Sem PapelSystem.DocIdHashGetResponse systemresp = SwaggerCall.call(
				"system-hash", Utils.getPassword(req.system), "GET", urlHash,
				systemreq, IEnfas Sem PapelSystem.DocIdHashGetResponse.class);

		String urlSignature = Utils.getUrl(req.system) + "/sign/" + req.ref;

		// Call document repository hash webservice
		IEnfas Sem PapelSystem.SignRefGetRequest systemsignreq = new IEnfas Sem PapelSystem.SignRefGetRequest();
		IEnfas Sem PapelSystem.SignRefGetResponse systemsignresp = SwaggerCall.call(
				"system-signature", Utils.getPassword(req.system), "GET",
				urlSignature, systemreq,
				IEnfas Sem PapelSystem.SignRefGetResponse.class);

		// Parse request
		String envelope = SwaggerUtils.base64Encode(systemsignresp.envelope);
		String time = SwaggerUtils.format(systemsignresp.time);
		String sha1 = SwaggerUtils.base64Encode(systemresp.sha1);
		String sha256 = SwaggerUtils.base64Encode(systemresp.sha256);

		// Verify: call bluc-server validate webservice. If there is an error,
		// it will throw an exception.
		IBlueCrystal.ValidatePostRequest q = new IBlueCrystal.ValidatePostRequest();
		q.time = SwaggerUtils.parse(time);
		q.sha1 = SwaggerUtils.base64Decode(sha1);
		q.sha256 = SwaggerUtils.base64Decode(sha256);
		q.crl = true;
		q.envelope = SwaggerUtils.base64Decode(envelope);
		IBlueCrystal.ValidatePostResponse s = SwaggerCall.call("bluc-validate",
				null, "POST", Utils.getUrlBluCServer() + "/validate", q,
				IBlueCrystal.ValidatePostResponse.class);

		String policy = s.policy;
		String policyversion = s.policyversion;
		String policyoid = s.policyoid;
		String cn = s.cn;
		String cpf = s.certdetails.cpf0;
		String status = s.status;

		resp.policy = policy;
		resp.policyversion = policyversion;
		resp.policyoid = policyoid;
		resp.cn = cn;
		resp.cpf = cpf;
		resp.status = status;
	}

	@Override
	public String getContext() {
		return "validar assinatura";
	}

}
