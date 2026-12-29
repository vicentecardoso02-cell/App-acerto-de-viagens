package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.local.AppLanguage
import com.example.data.local.ExpenseCategory
import com.example.data.local.FreightDirection
import com.example.data.local.PlaceType
import com.example.data.local.ReminderType
import com.example.data.local.TripStatus
import com.example.data.local.TruckStatus
import com.example.data.model.MaintenanceUrgency
import com.example.data.model.ReportPeriodType
import java.util.Locale

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.PT }

@Composable
@ReadOnlyComposable
fun tr(pt: String, en: String, es: String): String {
    return AppLocale.tr(LocalAppLanguage.current, pt, en, es)
}

object AppLocale {
    fun tr(lang: AppLanguage, pt: String, en: String, es: String): String = when (lang) {
        AppLanguage.PT -> pt
        AppLanguage.EN -> en
        AppLanguage.ES -> es
    }

    fun javaLocale(lang: AppLanguage): Locale = when (lang) {
        AppLanguage.PT -> Locale("pt", "BR")
        AppLanguage.EN -> Locale("en", "US")
        AppLanguage.ES -> Locale("es", "ES")
    }

    fun truckStatusLabel(status: TruckStatus, lang: AppLanguage): String = when (status) {
        TruckStatus.DISPONIVEL -> tr(lang, "Disponível", "Available", "Disponible")
        TruckStatus.EM_VIAGEM -> tr(lang, "Em Viagem", "On Trip", "En Viaje")
        TruckStatus.MANUTENCAO -> tr(lang, "Manutenção", "Maintenance", "Mantenimiento")
    }

    fun tripStatusLabel(status: TripStatus, lang: AppLanguage): String = when (status) {
        TripStatus.EM_ANDAMENTO -> tr(lang, "Em Andamento", "In Progress", "En Curso")
        TripStatus.CONCLUIDA -> tr(lang, "Concluída", "Completed", "Finalizada")
        TripStatus.CANCELADA -> tr(lang, "Cancelada", "Cancelled", "Cancelada")
    }

    fun freightDirectionLabel(direction: FreightDirection, lang: AppLanguage): String = when (direction) {
        FreightDirection.IDA -> tr(lang, "Ida", "Outbound", "Ida")
        FreightDirection.VOLTA -> tr(lang, "Volta", "Return", "Vuelta")
    }

    fun expenseCategoryLabel(category: ExpenseCategory, lang: AppLanguage): String = when (category) {
        ExpenseCategory.COMBUSTIVEL -> tr(lang, "Combustível", "Fuel", "Combustible")
        ExpenseCategory.PEDAGIO -> tr(lang, "Pedágio", "Toll", "Peaje")
        ExpenseCategory.MANUTENCAO -> tr(lang, "Manutenção", "Maintenance", "Mantenimiento")
        ExpenseCategory.DIARIA -> tr(lang, "Diária/Alim.", "Per diem/Food", "Viático/Comida")
        ExpenseCategory.COMISSAO -> tr(lang, "Comissão", "Commission", "Comisión")
        ExpenseCategory.PNEUS -> tr(lang, "Pneus", "Tires", "Neumáticos")
        ExpenseCategory.SEGURO -> tr(lang, "Seguro/IPVA", "Insurance/Tax", "Seguro/Impuesto")
        ExpenseCategory.OUTROS -> tr(lang, "Outros", "Other", "Otros")
    }

    fun reminderTypeLabel(type: ReminderType, lang: AppLanguage): String = when (type) {
        ReminderType.DESPESA -> tr(lang, "Despesa", "Expense", "Gasto")
        ReminderType.MANUTENCAO -> tr(lang, "Manutenção", "Maintenance", "Mantenimiento")
        ReminderType.DIARIA -> tr(lang, "Diária", "Per Diem", "Viático")
        ReminderType.GERAL -> tr(lang, "Geral", "General", "General")
    }

    fun placeTypeLabel(type: PlaceType, lang: AppLanguage): String = when (type) {
        PlaceType.POSTO -> tr(lang, "Posto", "Gas Station", "Estación")
        PlaceType.MECANICA -> tr(lang, "Mecânica", "Mechanic", "Taller")
        PlaceType.BORRACHARIA -> tr(lang, "Borracharia", "Tire Shop", "Gomería")
        PlaceType.PEDAGIO -> tr(lang, "Pedágio", "Toll", "Peaje")
        PlaceType.OUTROS -> tr(lang, "Outro", "Other", "Otro")
    }

    fun reportPeriodLabel(type: ReportPeriodType, lang: AppLanguage): String = when (type) {
        ReportPeriodType.SEMANAL -> tr(lang, "Semanal", "Weekly", "Semanal")
        ReportPeriodType.MENSAL -> tr(lang, "Mensal", "Monthly", "Mensual")
        ReportPeriodType.ANUAL -> tr(lang, "Anual", "Annual", "Anual")
        ReportPeriodType.POR_VIAGEM -> tr(lang, "Viagem", "Trip", "Viaje")
    }

    fun urgencyLabel(urgency: MaintenanceUrgency, lang: AppLanguage): String = when (urgency) {
        MaintenanceUrgency.OK -> tr(lang, "Em dia", "On track", "Al día")
        MaintenanceUrgency.ATENCAO -> tr(lang, "Atenção", "Attention", "Atención")
        MaintenanceUrgency.VENCIDA -> tr(lang, "Vencida", "Overdue", "Vencida")
    }

    fun maintenanceCategoryLabel(raw: String, lang: AppLanguage): String = when (raw.trim().lowercase()) {
        "pneus" -> tr(lang, "Pneus", "Tires", "Neumáticos")
        "revisão de rodas", "revisao de rodas" -> tr(lang, "Revisão de rodas", "Wheel inspection", "Revisión de ruedas")
        "elétrica", "eletrica" -> tr(lang, "Elétrica", "Electrical", "Eléctrica")
        "óleo e filtros", "oleo e filtros" -> tr(lang, "Óleo e Filtros", "Oil & Filters", "Aceite y Filtros")
        "preventiva" -> tr(lang, "Preventiva", "Preventive", "Preventiva")
        "corretiva" -> tr(lang, "Corretiva", "Corrective", "Correctiva")
        "freios" -> tr(lang, "Freios", "Brakes", "Frenos")
        else -> raw
    }

    fun tireActionLabel(raw: String, lang: AppLanguage): String = when (raw.trim().lowercase()) {
        "pneu novo" -> tr(lang, "Pneu novo", "New tire", "Neumático nuevo")
        "recapagem" -> tr(lang, "Recapagem", "Retreading", "Recapado")
        "rodízio", "rodizio" -> tr(lang, "Rodízio", "Rotation", "Rotación")
        "conserto / vulc." -> tr(lang, "Conserto / Vulc.", "Repair / Patch", "Reparación / Parche")
        "alinhamento / balanceamento" -> tr(lang, "Alinhamento / Balanceamento", "Alignment / Balancing", "Alineación / Balanceo")
        "calibragem" -> tr(lang, "Calibragem", "Tire pressure", "Calibración")
        else -> raw
    }

    fun wheelActionLabel(raw: String, lang: AppLanguage): String = when (raw.trim().lowercase()) {
        "troca de graxa" -> tr(lang, "Troca de graxa", "Grease change", "Cambio de grasa")
        "troca de rolamento" -> tr(lang, "Troca de rolamento", "Bearing replacement", "Cambio de rodamiento")
        "troca de lona de freio" -> tr(lang, "Troca de lona de freio", "Brake lining replacement", "Cambio de zapata de freno")
        "somente revisão", "somente revisao" -> tr(lang, "Somente revisão", "Inspection only", "Solo revisión")
        "troca de aranha" -> tr(lang, "Troca de aranha", "Spider replacement", "Cambio de araña")
        "troca de arruela" -> tr(lang, "Troca de arruela", "Washer replacement", "Cambio de arandela")
        "troca de porca" -> tr(lang, "Troca de porca", "Nut replacement", "Cambio de tuerca")
        "troca de retentor" -> tr(lang, "Troca de retentor", "Seal replacement", "Cambio de retén")
        else -> raw
    }

    fun tireSlotFullLabel(axleIndex: Int, slotCode: String, lang: AppLanguage): String {
        val axleLabel = tr(lang, "Eixo ${axleIndex + 1}", "Axle ${axleIndex + 1}", "Eje ${axleIndex + 1}")
        val posLabel = when (slotCode) {
            "E" -> tr(lang, "Esquerdo (Simples)", "Left (Single)", "Izquierdo (Simple)")
            "D" -> tr(lang, "Direito (Simples)", "Right (Single)", "Derecho (Simple)")
            "EE" -> tr(lang, "Esquerdo Externo", "Left Outer", "Izquierdo Externo")
            "EI" -> tr(lang, "Esquerdo Interno", "Left Inner", "Izquierdo Interno")
            "DI" -> tr(lang, "Direito Interno", "Right Inner", "Derecho Interno")
            "DE" -> tr(lang, "Direito Externo", "Right Outer", "Derecho Externo")
            else -> slotCode
        }
        return "$axleLabel • $posLabel"
    }

    fun wheelSlotFullLabel(axleIndex: Int, slotCode: String, lang: AppLanguage): String {
        val axleLabel = tr(lang, "Eixo ${axleIndex + 1}", "Axle ${axleIndex + 1}", "Eje ${axleIndex + 1}")
        val norm = when (slotCode.trim().uppercase()) {
            "E", "EE", "EI" -> "E"
            "D", "DI", "DE" -> "D"
            else -> slotCode.trim().uppercase()
        }
        val posLabel = when (norm) {
            "E" -> tr(lang, "Esquerdo", "Left", "Izquierdo")
            "D" -> tr(lang, "Direito", "Right", "Derecho")
            else -> slotCode
        }
        return "$axleLabel • $posLabel"
    }

    fun isOilAndFiltersCategory(raw: String): Boolean {
        val n = raw.trim().lowercase()
        return n == "óleo e filtros" || n == "oleo e filtros" || n == "oil & filters" || n == "aceite y filtros"
    }
}

