package com.alibd.jobmate

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream

class ToolsScreen(private val context: Context, private val close: () -> Unit) {
    private var pendingAction = "resize"
    private val activity get() = context as Activity

    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 20)) }
        val header = UiKit.horizontal(context)
        header.addView(UiKit.sectionTitle(context, "Image, PDF & Text Tools", "ছবি, PDF ও লেখার প্রয়োজনীয় টুলস"),
            LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(UiKit.text(context, "✕", 20f, AppColors.muted, true).apply {
            setOnClickListener { close() }
        })
        page.addView(header)
        UiKit.addGap(page, 14)

        page.addView(UiKit.text(context, "IMAGE TOOLS", 11f, AppColors.green, true))
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "Photo Resize", "300×300 preset অথবা নিজের Width × Height", "▧") {
            chooseImage("resize")
        })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "Signature Resize", "300×80 preset অথবা Custom Size", "✎") {
            chooseImage("signature")
        })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "Image Compress & Convert", "JPG · PNG · WebP · Quality control", "⇩") {
            chooseImage("compress")
        })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "Image Crop", "ছবির অংশ কেটে আলাদা করুন", "✂") { chooseImage("crop") })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "Image to Text (OCR)", "ছবি থেকে English/Latin লেখা শনাক্ত করুন", "Aa") { chooseImage("ocr") })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "Image to PDF", "এক বা একাধিক ছবি PDF-এ তৈরি করুন", "▤") { chooseImage("imagepdf") })
        UiKit.addGap(page, 14)

        page.addView(UiKit.text(context, "PDF TOOLS", 11f, AppColors.green, true))
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "PDF Preview", "PDF নির্বাচন করে পেজ সংখ্যা দেখুন", "▣") { choosePdf("preview") })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "PDF Merge", "একাধিক PDF এক ফাইলে যুক্ত করুন", "＋") { choosePdf("merge") })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "PDF Split", "পেজ নম্বর দিয়ে আলাদা PDF তৈরি", "⇥") { choosePdf("split") })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "PDF Rotate", "সব পেজ ৯০°/১৮০°/২৭০° ঘোরান", "↻") { choosePdf("rotate") })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "PDF to Image", "প্রথম পেজ PNG ছবিতে রূপান্তর", "▧") { choosePdf("toimage") })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "Text to PDF", "নিজের লেখা দিয়ে PDF তৈরি করুন", "T") {
            showTextEditor()
        })
        UiKit.addGap(page, 14)

        page.addView(UiKit.text(context, "TEXT TOOLS", 11f, AppColors.green, true))
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "Text Editor & Counter", "লেখা লিখুন, কপি করুন, শব্দ ও অক্ষর গুনুন", "Aa") {
            showTextEditor()
        })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "Uppercase / Lowercase", "লেখার অক্ষর বড় বা ছোট করুন", "⇧") {
            showCaseTool()
        })
        UiKit.addGap(page, 7)
        page.addView(UiKit.actionRow(context, "Word / DOCX to PDF", "DOCX থেকে PDF তৈরি করুন", "W") { chooseWord() })
        UiKit.addGap(page, 14)
        page.addView(UiKit.text(context,
            "ছবি প্রসেস করার পর ফাইলটি শেয়ার বা অন্য অ্যাপে সংরক্ষণ করতে পারবেন।",
            10f, AppColors.muted))
        return UiKit.scroll(context, page)
    }

    private fun chooseImage(action: String) {
        pendingAction = action
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, action == "imagepdf")
        }
        activity.startActivityForResult(intent, REQUEST_IMAGE)
    }

    private fun chooseWord() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        }
        activity.startActivityForResult(intent, REQUEST_WORD)
    }
    private fun choosePdf(action: String) {
        pendingAction = action
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/pdf"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, action == "merge")
        }
        activity.startActivityForResult(intent, REQUEST_PDF)
    }

    fun handleActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode != Activity.RESULT_OK || data == null) return
        val uri = data.data ?: data.clipData?.getItemAt(0)?.uri
        if (uri == null) return
        if (requestCode == REQUEST_WORD) {
            convertDocxToPdf(uri)
            return
        }
        if (requestCode == REQUEST_PDF) {
            val selected = mutableListOf<Uri>()
            data.clipData?.let { clip -> for (i in 0 until clip.itemCount) selected.add(clip.getItemAt(i).uri) }
            if (selected.isEmpty()) selected.add(uri)
            when (pendingAction) {
                "merge" -> mergePdfs(selected)
                "split" -> splitPdf(uri)
                "rotate" -> rotatePdf(uri)
                "toimage" -> pdfToImage(uri)
                else -> showPdfInfo(uri)
            }
            return
        }
        when (pendingAction) {
            "resize", "signature", "compress" -> showImageOptions(uri, pendingAction)
            "crop" -> cropImage(uri)
            "ocr" -> runOcr(uri)
            "imagepdf" -> {
                val uris = mutableListOf<Uri>()
                data.clipData?.let { clip -> for (i in 0 until clip.itemCount) uris.add(clip.getItemAt(i).uri) }
                if (uris.isEmpty()) uris.add(uri)
                createPdfFromImages(uris)
            }
        }
    }

    private fun showImageOptions(uri: Uri, action: String) {
        val presets = if (action == "signature") arrayOf("300 × 80 (Signature)", "Custom Size")
            else arrayOf("300 × 300 (Photo)", "Custom Size", "Original Size")
        AlertDialog.Builder(context).setTitle("Image Size")
            .setItems(presets) { _, which ->
                when {
                    action == "compress" -> showCompression(uri)
                    which == 0 -> processImage(uri, if (action == "signature") 300 else 300,
                        if (action == "signature") 80 else 300, "jpg", 85)
                    which == 1 -> showCustomSize(uri)
                    else -> processImage(uri, 0, 0, "jpg", 90)
                }
            }.setNegativeButton("Cancel", null).show()
    }

    private fun showCustomSize(uri: Uri) {
        val box = UiKit.vertical(context)
        box.setPadding(UiKit.dp(context, 20), UiKit.dp(context, 8), UiKit.dp(context, 20), UiKit.dp(context, 0))
        val width = EditText(context).apply { hint = "Width (px)"; inputType = 2; setText("500") }
        val height = EditText(context).apply { hint = "Height (px)"; inputType = 2; setText("500") }
        val lock = android.widget.CheckBox(context).apply { text = "Aspect Ratio Lock"; isChecked = true }
        box.addView(width); box.addView(height); box.addView(lock)
        AlertDialog.Builder(context).setTitle("Custom Image Size").setView(box)
            .setPositiveButton("Resize") { _, _ ->
                val w = width.text.toString().toIntOrNull() ?: 0
                val h = height.text.toString().toIntOrNull() ?: 0
                if (w !in 1..6000 || h !in 1..6000) { toast("Width ও Height 1–6000 px দিন"); return@setPositiveButton }
                val source = loadBitmap(uri) ?: return@setPositiveButton
                val finalH = if (lock.isChecked) (source.height.toFloat() * w / source.width).toInt().coerceAtLeast(1) else h
                processBitmap(Bitmap.createScaledBitmap(source, w, finalH, true), "resized_image.jpg", "image/jpeg", 90)
            }.setNegativeButton("Cancel", null).show()
    }

    private fun showCompression(uri: Uri) {
        AlertDialog.Builder(context).setTitle("Compress / Convert")
            .setItems(arrayOf("Compress JPG", "Convert to JPG", "Convert to PNG", "Convert to WebP")) { _, choice ->
                val bitmap = loadBitmap(uri) ?: return@setItems
                val format = when (choice) { 2 -> "png"; 3 -> "webp"; else -> "jpg" }
                val mime = when (format) { "png" -> "image/png"; "webp" -> "image/webp"; else -> "image/jpeg" }
                showQualityDialog(bitmap, format, mime)
            }.setNegativeButton("Cancel", null).show()
    }

    private fun showQualityDialog(bitmap: Bitmap, format: String, mime: String) {
        val box = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 20), UiKit.dp(context, 8), UiKit.dp(context, 20), UiKit.dp(context, 0)) }
        val quality = android.widget.SeekBar(context).apply { max = 90; progress = 65 }
        val label = UiKit.text(context, "Quality: 75%", 13f)
        quality.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: android.widget.SeekBar?, value: Int, fromUser: Boolean) { label.text = "Quality: ${value + 10}%" }
            override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
        })
        box.addView(label); box.addView(quality)
        AlertDialog.Builder(context).setTitle("Image Quality").setView(box)
            .setPositiveButton("Save") { _, _ ->
                val ext = if (format == "jpeg") "jpg" else format
                processBitmap(bitmap, "jobmate_converted.$ext", mime, quality.progress + 10, format)
            }.setNegativeButton("Cancel", null).show()
    }
    private fun processImage(uri: Uri, width: Int, height: Int, format: String, quality: Int) {
        val bitmap = loadBitmap(uri) ?: return
        val output = if (width > 0 && height > 0) Bitmap.createScaledBitmap(bitmap, width, height, true) else bitmap
        processBitmap(output, "jobmate_image.jpg", "image/jpeg", quality, format)
    }

    private fun loadBitmap(uri: Uri): Bitmap? = try {
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    } catch (e: Exception) { toast("ছবি পড়া যায়নি"); null }

    private fun processBitmap(bitmap: Bitmap, name: String, mime: String, quality: Int, format: String = "jpg") {
        try {
            val file = File(context.cacheDir, name)
            val compression = when (format.lowercase()) {
                "png" -> Bitmap.CompressFormat.PNG
                "webp" -> if (android.os.Build.VERSION.SDK_INT >= 30) Bitmap.CompressFormat.WEBP_LOSSY else Bitmap.CompressFormat.WEBP
                else -> Bitmap.CompressFormat.JPEG
            }
            FileOutputStream(file).use { out ->
                bitmap.compress(compression, quality.coerceIn(10, 100), out)
            }
            shareFile(file, mime)
        } catch (e: Exception) { toast("ছবি তৈরি করা যায়নি: ${e.message}") }
    }

    private fun createPdfFromImages(uris: List<Uri>) {
        try {
            val document = PdfDocument()
            uris.forEachIndexed { index, uri ->
                val bitmap = loadBitmap(uri) ?: return@forEachIndexed
                val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width.coerceAtLeast(1), bitmap.height.coerceAtLeast(1), index + 1).create()
                val page = document.startPage(pageInfo)
                page.canvas.drawBitmap(bitmap, 0f, 0f, null)
                document.finishPage(page)
            }
            val file = File(context.cacheDir, "jobmate_images.pdf")
            FileOutputStream(file).use { document.writeTo(it) }
            document.close()
            shareFile(file, "application/pdf")
        } catch (e: Exception) { toast("PDF তৈরি করা যায়নি: ${e.message}") }
    }


    private fun openRenderer(uri: Uri): Pair<android.graphics.pdf.PdfRenderer, android.os.ParcelFileDescriptor>? {
        return try {
            val fd = context.contentResolver.openFileDescriptor(uri, "r") ?: return null
            android.graphics.pdf.PdfRenderer(fd) to fd
        } catch (e: Exception) { toast("PDF পড়া যায়নি: " + e.message); null }
    }

    private fun showPdfInfo(uri: Uri) {
        val pair = openRenderer(uri) ?: return
        val count = pair.first.pageCount
        val preview = if (count > 0) {
            val page = pair.first.openPage(0)
            val scale = (900f / page.width).coerceAtMost(1.5f)
            val bitmap = Bitmap.createBitmap((page.width * scale).toInt(), (page.height * scale).toInt(), Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()
            android.widget.ImageView(context).apply { setImageBitmap(bitmap); adjustViewBounds = true; scaleType = android.widget.ImageView.ScaleType.FIT_CENTER }
        } else null
        pair.first.close(); pair.second.close()
        val content = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 16), UiKit.dp(context, 8), UiKit.dp(context, 16), UiKit.dp(context, 8)) }
        content.addView(UiKit.text(context, "মোট পৃষ্ঠা: " + count + "  •  প্রথম পৃষ্ঠার Preview", 12f, AppColors.muted))
        if (preview != null) content.addView(preview, LinearLayout.LayoutParams(-1, 440))
        AlertDialog.Builder(context).setTitle("PDF Preview").setView(content)
            .setPositiveButton("Share") { _, _ -> shareUri(uri, "application/pdf") }
            .setNegativeButton("বন্ধ", null).show()
    }

    private fun mergePdfs(uris: List<Uri>) {
        if (uris.size < 2) { toast("কমপক্ষে ২টি PDF নির্বাচন করুন"); return }
        try {
            val out = PdfDocument()
            var pageNo = 1
            uris.forEach { uri ->
                val pair = openRenderer(uri) ?: return@forEach
                for (i in 0 until pair.first.pageCount) {
                    val source = pair.first.openPage(i)
                    val bmp = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
                    source.render(bmp, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                    source.close()
                    val page = out.startPage(PdfDocument.PageInfo.Builder(bmp.width, bmp.height, pageNo++).create())
                    page.canvas.drawBitmap(bmp, 0f, 0f, null)
                    out.finishPage(page)
                    bmp.recycle()
                }
                pair.first.close(); pair.second.close()
            }
            val file = File(context.cacheDir, "jobmate_merged.pdf")
            FileOutputStream(file).use { out.writeTo(it) }
            out.close()
            shareFile(file, "application/pdf")
        } catch (e: Exception) { toast("PDF Merge হয়নি: " + e.message) }
    }

    private fun splitPdf(uri: Uri) {
        val pair = openRenderer(uri) ?: return
        val total = pair.first.pageCount
        pair.first.close(); pair.second.close()
        val input = EditText(context).apply { hint = "যেমন 1-3,5"; setText("1-" + total) }
        AlertDialog.Builder(context).setTitle("PDF Split").setMessage("মোট পৃষ্ঠা: " + total).setView(input)
            .setPositiveButton("Split") { _, _ ->
                val selected = linkedSetOf<Int>()
                input.text.toString().split(",").forEach { part ->
                    val bits = part.trim().split("-")
                    if (bits.size == 1) bits[0].toIntOrNull()?.let { if (it in 1..total) selected.add(it - 1) }
                    if (bits.size == 2) {
                        val a = bits[0].toIntOrNull() ?: 0
                        val b = bits[1].toIntOrNull() ?: 0
                        if (a in 1..total && b in a..total) for (n in a..b) selected.add(n - 1)
                    }
                }
                exportPdf(uri, selected.toList(), 0f)
            }.setNegativeButton("বাতিল", null).show()
    }

    private fun rotatePdf(uri: Uri) {
        val pair = openRenderer(uri) ?: return
        val count = pair.first.pageCount
        pair.first.close(); pair.second.close()
        AlertDialog.Builder(context).setTitle("PDF Rotate")
            .setItems(arrayOf("90°", "180°", "270°")) { _, which ->
                exportPdf(uri, (0 until count).toList(), arrayOf(90f, 180f, 270f)[which])
            }.setNegativeButton("বাতিল", null).show()
    }

    private fun exportPdf(uri: Uri, indices: List<Int>, angle: Float) {
        if (indices.isEmpty()) { toast("সঠিক পেজ নম্বর দিন"); return }
        val pair = openRenderer(uri) ?: return
        try {
            val out = PdfDocument()
            indices.forEachIndexed { index, pageIndex ->
                if (pageIndex !in 0 until pair.first.pageCount) return@forEachIndexed
                val source = pair.first.openPage(pageIndex)
                val bmp = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
                source.render(bmp, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                source.close()
                val matrix = android.graphics.Matrix().apply { postRotate(angle) }
                val finalBmp = if (angle == 0f) bmp else Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true).also { bmp.recycle() }
                val page = out.startPage(PdfDocument.PageInfo.Builder(finalBmp.width, finalBmp.height, index + 1).create())
                page.canvas.drawBitmap(finalBmp, 0f, 0f, null)
                out.finishPage(page)
                finalBmp.recycle()
            }
            val file = File(context.cacheDir, if (angle == 0f) "jobmate_split.pdf" else "jobmate_rotated.pdf")
            FileOutputStream(file).use { out.writeTo(it) }
            out.close()
            shareFile(file, "application/pdf")
        } catch (e: Exception) { toast("PDF তৈরি হয়নি: " + e.message) }
        finally { pair.first.close(); pair.second.close() }
    }

    private fun pdfToImage(uri: Uri) {
        val pair = openRenderer(uri) ?: return
        try {
            if (pair.first.pageCount == 0) { toast("PDF-এ পেজ নেই"); return }
            val source = pair.first.openPage(0)
            val scale = (1400f / source.width).coerceAtMost(2f)
            val bmp = Bitmap.createBitmap((source.width * scale).toInt(), (source.height * scale).toInt(), Bitmap.Config.ARGB_8888)
            source.render(bmp, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            source.close()
            val file = File(context.cacheDir, "jobmate_pdf_page.png")
            FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bmp.recycle()
            shareFile(file, "image/png")
        } catch (e: Exception) { toast("PNG তৈরি হয়নি: " + e.message) }
        finally { pair.first.close(); pair.second.close() }
    }

    private fun cropImage(uri: Uri) {
        val bmp = loadBitmap(uri) ?: return
        val box = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 18), UiKit.dp(context, 8), UiKit.dp(context, 18), UiKit.dp(context, 0)) }
        val x = EditText(context).apply { hint = "Left (px)"; inputType = 2; setText("0") }
        val y = EditText(context).apply { hint = "Top (px)"; inputType = 2; setText("0") }
        val w = EditText(context).apply { hint = "Width (px)"; inputType = 2; setText((bmp.width / 2).toString()) }
        val h = EditText(context).apply { hint = "Height (px)"; inputType = 2; setText((bmp.height / 2).toString()) }
        box.addView(UiKit.text(context, "ছবির মাপ: " + bmp.width + " × " + bmp.height + "px", 11f, AppColors.muted))
        box.addView(x); box.addView(y); box.addView(w); box.addView(h)
        AlertDialog.Builder(context).setTitle("Crop Image").setView(box).setPositiveButton("Crop") { _, _ ->
            val left = x.text.toString().toIntOrNull() ?: -1
            val top = y.text.toString().toIntOrNull() ?: -1
            val width = w.text.toString().toIntOrNull() ?: 0
            val height = h.text.toString().toIntOrNull() ?: 0
            if (left < 0 || top < 0 || width < 1 || height < 1 || left + width > bmp.width || top + height > bmp.height) {
                toast("Crop area ছবির সীমার মধ্যে দিন")
                return@setPositiveButton
            }
            processBitmap(Bitmap.createBitmap(bmp, left, top, width, height), "jobmate_crop.jpg", "image/jpeg", 90)
        }.setNegativeButton("বাতিল", null).show()
    }

    private fun runOcr(uri: Uri) {
        try {
            val image = com.google.mlkit.vision.common.InputImage.fromFilePath(context, uri)
            val recognizer = com.google.mlkit.vision.text.TextRecognition.getClient(com.google.mlkit.vision.text.latin.TextRecognizerOptions.DEFAULT_OPTIONS)
            toast("ছবি থেকে লেখা শনাক্ত হচ্ছে…")
            recognizer.process(image).addOnSuccessListener { result ->
                val editor = EditText(context).apply { setText(result.text); minLines = 6; textSize = 14f }
                AlertDialog.Builder(context).setTitle("OCR Result").setView(editor)
                    .setPositiveButton("Copy") { _, _ -> copyText(editor.text.toString()) }
                    .setNeutralButton("Save PDF") { _, _ -> createTextPdf(editor.text.toString()) }
                    .setNegativeButton("বন্ধ", null).show()
            }.addOnFailureListener { toast("OCR ব্যর্থ: " + it.localizedMessage) }
                .addOnCompleteListener { recognizer.close() }
        } catch (e: Exception) { toast("ছবি পড়া যায়নি: " + e.message) }
    }

    private fun convertDocxToPdf(uri: Uri) {
        try {
            var xml = ""
            context.contentResolver.openInputStream(uri)?.use { stream ->
                java.util.zip.ZipInputStream(stream).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        if (entry.name == "word/document.xml") {
                            xml = zip.readBytes().toString(Charsets.UTF_8)
                            break
                        }
                        entry = zip.nextEntry
                    }
                }
            }
            if (xml.isBlank()) throw IllegalArgumentException("DOCX content পাওয়া যায়নি")
            val parser = android.util.Xml.newPullParser()
            parser.setInput(java.io.StringReader(xml))
            val text = StringBuilder()
            var event = parser.eventType
            while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                if (event == org.xmlpull.v1.XmlPullParser.START_TAG && parser.name == "t") {
                    text.append(parser.nextText())
                } else if (event == org.xmlpull.v1.XmlPullParser.END_TAG && parser.name == "p") {
                    text.append("\n")
                }
                event = parser.next()
            }
            if (text.isBlank()) throw IllegalArgumentException("DOCX-এ পাঠযোগ্য লেখা নেই")
            createTextPdf(text.toString())
        } catch (e: Exception) {
            toast("DOCX রূপান্তর হয়নি: " + (e.localizedMessage ?: "অজানা সমস্যা"))
        }
    }
    private fun showTextEditor() {
        val box = UiKit.vertical(context).apply { setPadding(UiKit.dp(context, 18), UiKit.dp(context, 8), UiKit.dp(context, 18), UiKit.dp(context, 0)) }
        val input = EditText(context).apply {
            hint = "এখানে আপনার লেখা লিখুন..."
            minLines = 7
            gravity = android.view.Gravity.TOP
        }
        val count = UiKit.text(context, "শব্দ: 0  |  অক্ষর: 0", 11f, AppColors.muted)
        input.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, countOld: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, countNew: Int) {
                val value = s?.toString().orEmpty()
                count.text = "শব্দ: ${value.trim().split(Regex("\\s+")).count { it.isNotBlank() }}  |  অক্ষর: ${value.length}"
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        box.addView(input); box.addView(count)
        AlertDialog.Builder(context).setTitle("Text Editor").setView(box)
            .setNeutralButton("Copy") { _, _ ->
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("JobMate Text", input.text))
                toast("লেখা কপি হয়েছে")
            }
            .setPositiveButton("Text to PDF") { _, _ -> createTextPdf(input.text.toString()) }
            .setNegativeButton("বন্ধ", null).show()
    }

    private fun showCaseTool() {
        val input = EditText(context).apply { hint = "লেখা লিখুন"; minLines = 4 }
        AlertDialog.Builder(context).setTitle("Uppercase / Lowercase").setView(input)
            .setPositiveButton("UPPERCASE") { _, _ -> copyText(input.text.toString().uppercase()) }
            .setNeutralButton("lowercase") { _, _ -> copyText(input.text.toString().lowercase()) }
            .setNegativeButton("বন্ধ", null).show()
    }

    private fun copyText(value: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("JobMate", value))
        toast("রূপান্তরিত লেখা কপি হয়েছে")
    }

    private fun createTextPdf(value: String) {
        if (value.isBlank()) { toast("আগে কিছু লেখা লিখুন"); return }
        try {
            val doc = PdfDocument()
            val paint = android.graphics.Paint().apply { textSize = 14f; color = android.graphics.Color.BLACK }
            val lines = value.split("\n")
            val pageHeight = 842
            var pageNumber = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(595, pageHeight, pageNumber).create())
            var canvas = page.canvas
            var y = 48f
            lines.forEach { line ->
                if (y > pageHeight - 40) {
                    doc.finishPage(page); pageNumber++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(595, pageHeight, pageNumber).create())
                    canvas = page.canvas; y = 48f
                }
                canvas.drawText(line.take(90), 40f, y, paint); y += 22f
            }
            doc.finishPage(page)
            val file = File(context.cacheDir, "jobmate_text.pdf")
            FileOutputStream(file).use { doc.writeTo(it) }; doc.close()
            shareFile(file, "application/pdf")
        } catch (e: Exception) { toast("PDF তৈরি করা যায়নি") }
    }

    private fun shareFile(file: File, mime: String) {
        val uri = androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        shareUri(uri, mime)
    }

    private fun shareUri(uri: Uri, mime: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mime; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "JobMate দিয়ে শেয়ার করুন"))
    }

    private fun toast(message: String) = Toast.makeText(context, message, Toast.LENGTH_LONG).show()

    companion object {
        const val REQUEST_IMAGE = 7411
        const val REQUEST_PDF = 7412
        const val REQUEST_WORD = 7413
    }
}
