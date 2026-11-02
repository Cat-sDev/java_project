package application.util;

import application.exception.DAOException;
import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Envoi réel des emails par SMTP via Jakarta Mail.
 *
 * Configuration dans email.properties (ou variables d'environnement) :
 *   smtp.host, smtp.port, smtp.user, smtp.password, smtp.from, smtp.from.name
 *
 * Gmail : utiliser un "mot de passe d'application" (pas le mot de passe du compte).
 */
public class SmtpEmailService extends EmailService {

    private static final String CHEMIN_LOGO = "/pictures/logo.png";
    private static final String CID_LOGO = "logo-pharmacie";

    private final String host;
    private final int port;
    private final String utilisateur;
    private final String motDePasse;
    private final String expediteurEmail;
    private final String expediteurNom;

    public SmtpEmailService(String host, int port, String utilisateur, String motDePasse,
                            String expediteurEmail, String expediteurNom) {
        this.host = host;
        this.port = port;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
        this.expediteurEmail = expediteurEmail;
        this.expediteurNom = expediteurNom;
    }

    @Override
    public void envoyerReinitialisation(String destinataire, String tokenClair) {
        byte[] logo = chargerLogo();
        String marque = expediteurNom == null || expediteurNom.isBlank()
                ? "Tawfekh Pharmacie"
                : expediteurNom.trim();
        String marqueHtml = echapperHtml(marque);
        String html = construireHtml(tokenClair, marqueHtml, logo != null);

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "15000");
        props.put("mail.smtp.writetimeout", "15000");
        if (port == 465) {
            props.put("mail.smtp.ssl.enable", "true");
        } else {
            props.put("mail.smtp.starttls.enable", "true");
        }

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(utilisateur, motDePasse);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(expediteurEmail, marque, "UTF-8"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinataire));
            message.setSubject("Réinitialisation de votre mot de passe - " + marque, "UTF-8");

            MimeBodyPart corps = new MimeBodyPart();
            corps.setContent(html, "text/html; charset=UTF-8");

            MimeMultipart multipart = new MimeMultipart("related");
            multipart.addBodyPart(corps);

            if (logo != null) {
                DataSource source = new ByteArrayDataSource(logo, "image/png");
                MimeBodyPart image = new MimeBodyPart();
                image.setDataHandler(new DataHandler(source));
                image.setHeader("Content-ID", "<" + CID_LOGO + ">");
                image.setDisposition(MimeBodyPart.INLINE);
                image.setFileName("logo-pharmacie.png");
                multipart.addBodyPart(image);
            }

            message.setContent(multipart);

            Transport.send(message);
            Log.info("Email de réinitialisation envoyé à " + destinataire);
        } catch (MessagingException | IOException e) {
            throw new DAOException("Impossible d'envoyer l'email de réinitialisation", e);
        }
    }

    private static byte[] chargerLogo() {
        try (InputStream entree = SmtpEmailService.class.getResourceAsStream(CHEMIN_LOGO)) {
            return entree == null ? null : entree.readAllBytes();
        } catch (IOException e) {
            Log.alerte("Logo indisponible pour l'email : " + e.getMessage());
            return null;
        }
    }

    private static String construireHtml(String tokenClair, String marque, boolean avecLogo) {
        String logoHtml = avecLogo
                ? "<img src=\"cid:" + CID_LOGO + "\" width=\"64\" height=\"64\" alt=\"" + marque + "\" "
                        + "style=\"display:block;width:64px;height:64px;margin:0 auto 12px;"
                        + "border-radius:16px;border:2px solid #d4af37;background:#ffffff;padding:4px\">"
                : "";

        return "<!DOCTYPE html><html lang=\"fr\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                + "<title>Réinitialisation du mot de passe</title></head>"
                + "<body style=\"margin:0;padding:24px 12px;background:#f0fdf4;"
                + "font-family:Arial,Helvetica,sans-serif;color:#0f172a\">"
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" "
                + "style=\"border-collapse:collapse\"><tr><td align=\"center\">"
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" "
                + "style=\"max-width:540px;border-collapse:separate;background:#ffffff;"
                + "border:1px solid #d1fae5;border-radius:18px;overflow:hidden\">"
                + "<tr><td style=\"padding:26px 28px 24px;text-align:center;background:#064e3b\">"
                + logoHtml
                + "<div style=\"font-size:21px;font-weight:bold;color:#ffffff;letter-spacing:.3px\">"
                + marque + "</div>"
                + "<div style=\"margin-top:5px;font-size:10px;font-weight:bold;letter-spacing:3px;"
                + "color:#a7f3d0\">ESPACE PHARMACEUTIQUE</div>"
                + "</td></tr>"
                + "<tr><td style=\"padding:30px 28px 10px\">"
                + "<h1 style=\"margin:0 0 10px;font-size:19px;line-height:1.3;color:#064e3b\">"
                + "Réinitialisation de votre mot de passe</h1>"
                + "<p style=\"margin:0 0 18px;font-size:14px;line-height:1.6;color:#334155\">"
                + "Vous avez demandé à réinitialiser le mot de passe de votre compte. "
                + "Saisissez le code ci-dessous dans l'application.</p>"
                + "<div style=\"margin:0 0 18px;padding:18px 16px;text-align:center;"
                + "background:#ecfdf5;border:1px solid #a7f3d0;border-radius:12px\">"
                + "<div style=\"font-size:10px;font-weight:bold;letter-spacing:2px;"
                + "color:#047857;margin-bottom:8px\">VOTRE CODE</div>"
                + "<div style=\"font-size:28px;font-weight:bold;letter-spacing:8px;color:#064e3b\">"
                + echapperHtml(tokenClair) + "</div>"
                + "</div>"
                + "<p style=\"margin:0 0 10px;font-size:13px;line-height:1.6;color:#475569\">"
                + "Ce code expire dans <strong>30 minutes</strong> et ne peut être utilisé "
                + "qu'une seule fois.</p>"
                + "<p style=\"margin:0;font-size:13px;line-height:1.6;color:#64748b\">"
                + "Si vous n'êtes pas à l'origine de cette demande, ignorez simplement cet email : "
                + "votre mot de passe reste inchangé.</p>"
                + "</td></tr>"
                + "<tr><td style=\"padding:16px 28px 22px\">"
                + "<div style=\"height:1px;background:#d1fae5;margin-bottom:14px\"></div>"
                + "<p style=\"margin:0;font-size:11px;line-height:1.5;color:#94a3b8;"
                + "text-align:center\">Email automatique envoyé par "
                + "<strong style=\"color:#047857\">" + marque + "</strong>.<br>"
                + "Merci de ne pas répondre à ce message.</p>"
                + "</td></tr>"
                + "</table></td></tr></table></body></html>";
    }

    private static String echapperHtml(String valeur) {
        return valeur.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
