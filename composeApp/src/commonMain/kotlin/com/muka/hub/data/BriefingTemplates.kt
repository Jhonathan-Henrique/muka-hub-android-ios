package com.muka.hub.data

import com.muka.hub.model.BriefingTemplate
import com.muka.hub.model.Creator
import com.muka.hub.model.Language
import com.muka.hub.util.format

/** Textos prontos. {handle} e {offer} são preenchidos pelo app; [colchetes] são para a equipe completar. */
object BriefingTemplates {

    val invite = BriefingTemplate(
        id = "invite",
        title = "Initial Invite",
        description = "First contact with a new creator",
        pt = """
            Oi, {handle}! Tudo bem?

            Aqui é [seu nome], da equipe Muka. Acompanhamos o seu conteúdo e achamos que ele combina muito com uma campanha da [marca].

            Você teria interesse em participar? Se sim, me envie por favor:
            • Seu valor para 1 vídeo
            • Média de visualizações dos últimos vídeos
            • Contato de WhatsApp ou da sua assessoria

            Obrigado! Fico no aguardo.
        """.trimIndent(),
        en = """
            Hi {handle}! How are you?

            This is [your name] from the Muka team. We have been following your content and think it is a great match for a [brand] campaign.

            Would you be interested in joining? If so, please send us:
            • Your rate for 1 video
            • Average views on your recent videos
            • Your WhatsApp or your manager's contact

            Thank you! Looking forward to hearing from you.
        """.trimIndent(),
    )

    val counterOffer = BriefingTemplate(
        id = "counter",
        title = "Counter-offer",
        description = "Negotiate the asking price",
        pt = """
            Oi, {handle}! Obrigado por enviar o seu valor.

            Conversamos com a marca e, para esta campanha, conseguimos chegar em {offer} por:
            • 1 vídeo publicado no seu perfil
            • Ad Code (autorização de anúncio) válido por 180 dias

            Se o resultado for bom, queremos seguir com novas campanhas. Podemos fechar assim?
        """.trimIndent(),
        en = """
            Hi {handle}! Thank you for sharing your rate.

            We talked to the brand and, for this campaign, we can offer {offer} for:
            • 1 video posted on your profile
            • Ad Code (ad authorization) valid for 180 days

            If it performs well, we would love to continue with new campaigns. Do we have a deal?
        """.trimIndent(),
    )

    val rules = BriefingTemplate(
        id = "rules",
        title = "Briefing Rules + Ad Code 180d",
        description = "Content rules and ad authorization",
        pt = """
            📋 BRIEFING DA CAMPANHA
            Creator: {handle}
            Valor combinado: {offer}

            1. Envie o roteiro para aprovação antes de gravar.
            2. Envie o vídeo para aprovação antes de publicar.
            3. Mostre o produto com clareza nos primeiros segundos.
            4. Não mencione nem mostre marcas concorrentes.
            5. Sinalize o conteúdo como publicidade.
            6. Mantenha o vídeo no perfil por pelo menos 180 dias.

            🔑 AD CODE (180 DIAS)
            Após publicar, gere o código de autorização de anúncio com validade de 180 dias e envie neste chat com o link do vídeo.

            Data de publicação: [data]
            Hashtags e menções: [hashtags]
        """.trimIndent(),
        en = """
            📋 CAMPAIGN BRIEFING
            Creator: {handle}
            Agreed amount: {offer}

            1. Send the script for approval before filming.
            2. Send the video for approval before posting.
            3. Show the product clearly in the first few seconds.
            4. Do not mention or show competing brands.
            5. Label the content as advertising.
            6. Keep the video on your profile for at least 180 days.

            🔑 AD CODE (180 DAYS)
            After posting, generate the ad authorization code valid for 180 days and send it in this chat with the video link.

            Posting date: [date]
            Hashtags and mentions: [hashtags]
        """.trimIndent(),
    )

    val payment = BriefingTemplate(
        id = "payment",
        title = "Payment Follow-up",
        description = "Collect the payment details",
        pt = """
            Oi, {handle}! Obrigado pela entrega. 🎉

            Para liberar o pagamento de {offer}, me envie por favor:
            • Link do vídeo publicado
            • Ad Code (180 dias)
            • Nome completo ou razão social e dados para pagamento
            • Nota fiscal, se aplicável

            Previsão de pagamento: [data]. Aviso por aqui assim que for enviado!
        """.trimIndent(),
        en = """
            Hi {handle}! Thank you for the great work. 🎉

            To release your payment of {offer}, please send us:
            • Link to the published video
            • Ad Code (180 days)
            • Full name or company name and payment details
            • Invoice, if applicable

            Expected payment date: [date]. I will let you know here as soon as it is sent!
        """.trimIndent(),
    )

    val all = listOf(invite, counterOffer, rules, payment)

    fun fill(template: BriefingTemplate, creator: Creator, language: Language): String =
        template.text(language)
            .replace("{handle}", "@${creator.handle}")
            .replace("{offer}", creator.currentOffer?.format() ?: emptyOffer(language))

    /** Versão genérica, com marcadores visíveis, para a aba Briefings. */
    fun preview(template: BriefingTemplate, language: Language): String =
        template.text(language).replace("{handle}", "[@handle]").replace("{offer}", emptyOffer(language))

    private fun emptyOffer(language: Language) = if (language == Language.PT) "[valor]" else "[amount]"

    fun whatsappGreeting(creator: Creator): String =
        "Oi, @${creator.handle}! Tudo bem? Aqui é da equipe Muka. Podemos falar sobre a campanha?"

    /** Bilíngue porque o grupo reúne o creator, a equipe do Brasil e a da China. */
    fun campaignGroup(creator: Creator): String = """
        🇧🇷 × 🇨🇳 Campanha [marca] | @${creator.handle}

        🇧🇷 Olá, @${creator.handle}! Este é o grupo oficial da campanha. Aqui vamos alinhar roteiro, aprovações, Ad Code (180 dias) e pagamento.
        Valor combinado: ${creator.currentOffer?.format() ?: "[valor]"}

        🇨🇳 Hi team! This is the official campaign group with @${creator.handle}. We will use it for the script, approvals, Ad Code (180 days) and payment.
        Agreed amount: ${creator.currentOffer?.format() ?: "[amount]"}

        Próximo passo / Next step: [briefing]
    """.trimIndent()
}
