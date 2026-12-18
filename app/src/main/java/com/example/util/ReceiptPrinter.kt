package com.example.util

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.model.OrderEntity
import com.example.data.model.OrderLineItem
import kotlinx.serialization.json.Json

object ReceiptPrinter {
    private val json = Json { ignoreUnknownKeys = true }

    fun parseItems(order: OrderEntity): List<OrderLineItem> {
        return try {
            json.decodeFromString<List<OrderLineItem>>(order.itemsJson)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun buildPlainTextReceipt(order: OrderEntity): String {
        val items = parseItems(order)
        return buildString {
            appendLine("===============================")
            appendLine("         POONAM CAKE           ")
            appendLine("  Bakery, Cakes & Snack Store  ")
            appendLine("===============================")
            appendLine("Bill ID   : ${order.id}")
            appendLine("Barcode   : ${order.barcode}")
            appendLine("Date      : ${FormatUtils.formatDisplayDate(order.orderDate)}")
            appendLine("Customer  : ${order.customerName}")
            if (order.customerPhone.isNotBlank()) {
                appendLine("Phone     : ${order.customerPhone}")
            }
            if (order.deliveryDate.isNotBlank()) {
                appendLine(
                    "Delivery  : ${FormatUtils.formatDisplayDate(order.deliveryDate)} ${order.deliveryTime}"
                )
            }
            appendLine("-------------------------------")
            items.forEach { item ->
                appendLine("${item.name} x${item.quantity} = ${FormatUtils.formatRupees(item.lineTotal)}")
                if (item.customNote.isNotBlank()) {
                    appendLine("  Note: ${item.customNote}")
                }
            }
            appendLine("-------------------------------")
            appendLine("Subtotal  : ${FormatUtils.formatRupees(order.subtotal)}")
            if (order.discountAmount > 0) {
                appendLine("Discount  : -${FormatUtils.formatRupees(order.discountAmount)}")
            }
            appendLine("FINAL TOTAL: ${FormatUtils.formatRupees(order.totalAmount)}")
            appendLine("Payment   : ${order.paymentStatus}")
            if (order.advancePaid > 0 && order.totalAmount > order.advancePaid) {
                val balance = order.totalAmount - order.advancePaid
                appendLine("Advance   : ${FormatUtils.formatRupees(order.advancePaid)}")
                appendLine("Balance   : ${FormatUtils.formatRupees(balance)}")
            }
            appendLine("===============================")
            appendLine("Thank you for visiting Poonam Cake!")
        }
    }

    fun shareReceiptText(context: Context, order: OrderEntity) {
        val text = buildPlainTextReceipt(order)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Poonam Cake Receipt - ${order.id}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Receipt"))
    }

    fun printOrSavePdfReceipt(context: Context, order: OrderEntity) {
        val items = parseItems(order)
        val rowsHtml = items.joinToString("") { item ->
            val noteHtml = if (item.customNote.isNotBlank()) {
                "<div style='font-size:11px;color:#6E574D;'>Note: ${escapeHtml(item.customNote)}</div>"
            } else ""
            """
            <tr>
              <td style='padding:8px 0;border-bottom:1px dashed #E6D5CC;'>
                ${escapeHtml(item.name)}$noteHtml
              </td>
              <td style='padding:8px 6px;text-align:center;border-bottom:1px dashed #E6D5CC;'>${item.quantity}</td>
              <td style='padding:8px 0;text-align:right;border-bottom:1px dashed #E6D5CC;'>${FormatUtils.formatRupees(item.lineTotal)}</td>
            </tr>
            """.trimIndent()
        }

        val deliveryBlock = if (order.deliveryDate.isNotBlank()) {
            "<p style='margin:4px 0;'><strong>Delivery:</strong> ${FormatUtils.formatDisplayDate(order.deliveryDate)} ${escapeHtml(order.deliveryTime)}</p>"
        } else ""

        val discountRow = if (order.discountAmount > 0) {
            "<tr><td>Discount</td><td style='text-align:right;color:#237A4B;'>-${FormatUtils.formatRupees(order.discountAmount)}</td></tr>"
        } else ""

        val balanceRow = if (order.advancePaid > 0 && order.totalAmount > order.advancePaid) {
            "<tr><td>Advance Paid</td><td style='text-align:right;'>${FormatUtils.formatRupees(order.advancePaid)}</td></tr>" +
                "<tr><td><strong>Balance Due</strong></td><td style='text-align:right;color:#B83B5E;'><strong>${FormatUtils.formatRupees(order.totalAmount - order.advancePaid)}</strong></td></tr>"
        } else ""

        val html = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8"/>
              <style>
                body { font-family: sans-serif; color: #2A1B14; padding: 24px; max-width: 420px; margin: 0 auto; }
                .header { text-align: center; border-bottom: 2px solid #B83B5E; padding-bottom: 12px; margin-bottom: 14px; }
                .brand { font-size: 24px; font-weight: bold; color: #B83B5E; margin: 0; }
                .sub { font-size: 12px; color: #6E574D; margin: 4px 0 0; }
                table { width: 100%; border-collapse: collapse; font-size: 13px; }
                .totals td { padding: 4px 0; }
                .grand { font-size: 17px; font-weight: bold; border-top: 2px solid #5D3A29; padding-top: 8px; }
                .footer { text-align: center; margin-top: 20px; font-size: 12px; color: #6E574D; }
              </style>
            </head>
            <body>
              <div class="header">
                <p class="brand">Poonam Cake</p>
                <p class="sub">Fresh Bakery, Celebration Cakes &amp; Snacks</p>
              </div>
              <div style="font-size:13px;margin-bottom:12px;">
                <p style="margin:4px 0;"><strong>Bill No:</strong> ${escapeHtml(order.id)} &nbsp;|&nbsp; <strong>Barcode:</strong> ${escapeHtml(order.barcode)}</p>
                <p style="margin:4px 0;"><strong>Order Date:</strong> ${FormatUtils.formatDisplayDate(order.orderDate)}</p>
                <p style="margin:4px 0;"><strong>Customer:</strong> ${escapeHtml(order.customerName)} ${if (order.customerPhone.isNotBlank()) "(${escapeHtml(order.customerPhone)})" else ""}</p>
                $deliveryBlock
              </div>
              <table>
                <thead>
                  <tr style="border-bottom:2px solid #5D3A29;text-align:left;">
                    <th style="padding-bottom:6px;">Item</th>
                    <th style="padding-bottom:6px;text-align:center;">Qty</th>
                    <th style="padding-bottom:6px;text-align:right;">Amt</th>
                  </tr>
                </thead>
                <tbody>
                  $rowsHtml
                </tbody>
              </table>
              <table class="totals" style="margin-top:12px;">
                <tr><td>Subtotal</td><td style="text-align:right;">${FormatUtils.formatRupees(order.subtotal)}</td></tr>
                $discountRow
                <tr><td class="grand">Final Total</td><td class="grand" style="text-align:right;">${FormatUtils.formatRupees(order.totalAmount)}</td></tr>
                <tr><td>Payment Status</td><td style="text-align:right;">${escapeHtml(order.paymentStatus)}</td></tr>
                $balanceRow
              </table>
              <div class="footer">
                Thank you for celebrating with Poonam Cake!
              </div>
            </body>
            </html>
        """.trimIndent()

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    ?: return
                val adapter = webView.createPrintDocumentAdapter("PoonamCake_${order.id}")
                printManager.print(
                    "PoonamCake_${order.id}",
                    adapter,
                    PrintAttributes.Builder().build()
                )
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
