package com.techreier.edrops.controllers

import com.techreier.edrops.calc.CalcDouble
import com.techreier.edrops.calc.MAX_CALC_INPUT_SIZE
import com.techreier.edrops.calc.MultiExpr
import com.techreier.edrops.calc.Op
import com.techreier.edrops.calc.utils.*
import com.techreier.edrops.config.Menu
import com.techreier.edrops.data.Docs
import com.techreier.edrops.data.Docs.DocIndex
import com.techreier.edrops.data.lab.Lab
import com.techreier.edrops.data.lab.Scratchpad
import com.techreier.edrops.exceptions.CalcException
import com.techreier.edrops.exceptions.ParseException
import com.techreier.edrops.forms.CalcForm
import com.techreier.edrops.util.Trace
import com.techreier.edrops.util.Trace.info
import com.techreier.edrops.util.formatCompact
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import java.text.DecimalFormatSymbols
import kotlin.math.roundToInt

const val CALC = "calc"
const val CALC_DIR = "/$CALC"

@Controller
@RequestMapping(CALC_DIR)
class CalcController(
    val ctx: Context,
) : BaseController(ctx) {

    @GetMapping
    fun calc(
        request: HttpServletRequest,
        response: HttpServletResponse,
        model: Model,
        redirectAttributes: RedirectAttributes,
    ): String {
        val calcForm = (model.getAttribute("calcForm") as CalcForm?)?: CalcForm()
        val selected = (model.getAttribute("selected") as Boolean?) ?: false
        model.addAttribute("calcForm", calcForm)
        val docIndex = prepare(model, request, response,  calcForm, selected)
        if (docIndex.error || docIndex.index < 0) {
            redirectAttributes.addFlashAttribute("warning", "blogNotFound")
            return "redirect:/$HOME_DIR"
        }
        operatorHelp(model)
        return "calc"
    }

    @PostMapping
    fun calculate(
        redirectAttributes: RedirectAttributes,
        calcForm: CalcForm,
        bindingResult: BindingResult,
        action: String,
        reset: String?,
        request: HttpServletRequest,
        response: HttpServletResponse,
        model: Model,
    ): String {
        val decimalSeparator = DecimalFormatSymbols(LocaleContextHolder.getLocale()).decimalSeparator
        val input = calcForm.calcInput
        val calc = CalcDouble()
        if (input.length > MAX_CALC_INPUT_SIZE) {
            val args = arrayOf(input.length.toString(), MAX_CALC_INPUT_SIZE.toString())
            bindingResult.reject("error.parse.InputSizeExceeded", args, "input size Exceeded")
        } else {
            if ((action == "select") || (reset != null)) {
                redirectAttributes.addFlashAttribute("calcForm", calcForm)
                redirectAttributes.addFlashAttribute("selected", true)
                return "redirect:$CALC_DIR"
            }
            calc.decimalSeparator = decimalSeparator
            try {
                Trace.debug { "Multiexpr: $input" }
                val expr = MultiExpr(calc, input)
                expr.parse()
                expr.calculate()
            } catch (e: ParseException) {
                val err = e.parseError
                Trace.warn { "parse error: ${"error.parse." + err.key} operator=${err}" }
                val args = arrayOf(err.oper)
                bindingResult.reject("error.parse." + err.key, args, "parse error")
                model.addAttribute("errorText", errorIndicator(input, e.parseError))
            } catch (e: CalcException) {
                val args = arrayOf(e.oper)
                bindingResult.reject("error.calc." + e.key, args, "calculation error")
                model.addAttribute("errorText", e.errorIndicator)
            }
        }
        if (bindingResult.hasErrors() ) {
            info { "calc input error" }
            val docIndex = prepare(model, request, response, calcForm)
            if (docIndex.index < 0) {
                redirectAttributes.addFlashAttribute("warning", "blogNotFound")
                return "redirect:/$HOME_DIR"
            }
            model.addAttribute("calcForm", calcForm)
            calc.customVariables = emptySet()
            calc.customFunctions = emptySet()
            operatorHelp(model)
            return CALC
        }
        redirectAttributes.addFlashAttribute("calcForm", calcForm)

        //TODO ReierAsk change when VarType.INTEGER is used e.g. for graph types. Radians is temporarily removed
        val formattedVars = calc.vars.entries
            .filter { (op, _) -> op != Op.RADIANS }
            .associate { (op, value) ->
            val formatted = when (op.varType) {
                VarType.BOOLEAN -> if (value > 0.5) "true" else "false"
                VarType.INTEGER -> if (value.isFinite()) value.roundToInt().toString() else
                    value.formatCompact(calc.decimals, decimalSeparator)
                VarType.NUMBER -> value.formatCompact(calc.decimals, decimalSeparator)
            }
            op to formatted
        }
        redirectAttributes.addFlashAttribute("vars", formattedVars)
        redirectAttributes.addFlashAttribute("printRows", calc.printRows)
        info(calc.logBuffer.toString()) //TODO ReierAsk fjern
        redirectAttributes.addFlashAttribute("logBuffer", calc.logBuffer.toString())
        operatorHelp(model)
        return "redirect:$CALC_DIR"
    }

    private fun prepare(
        model: Model,
        request: HttpServletRequest,
        response: HttpServletResponse,
        calcForm: CalcForm,
        selected: Boolean = false
    ): DocIndex {
        val index = calcForm.exprIndex
        val blogParams = fetchBlogParams(model, request, response, Menu.LAB)
        val docIndex = Docs.getDocIndex(Docs.calc, blogParams.oldLangCode, blogParams.usedLangCode, CALC)

        var selectedExpr = Scratchpad.en()
        val subjects = buildList {
            for (item in Lab.expressions) {
                if (item.langCode == blogParams.usedLangCode) {
                    if (size == index) selectedExpr = item
                    add(item.subject)
                }
            }
        }

        if (selected) calcForm.calcInput = selectedExpr.expr

        model.addAttribute("subjects", subjects)
        model.addAttribute("expr", selectedExpr.subject)

        val about = markdown.toHtml(selectedExpr.about)
        model.addAttribute("about", about)
        model.addAttribute("calcForm", calcForm)
        if (docIndex.index >= 0) {
            val doc = Docs.calc[docIndex.index]
            val docText: String = markdown.toHtml(doc, CALC_DIR).html
            model.addAttribute("doc", doc)
            model.addAttribute("docText", docText)
            model.addAttribute("maxCalcInputSize", MAX_CALC_INPUT_SIZE)
        }
        return docIndex
    }

}
