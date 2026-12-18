package com.alibd.jobmate

import android.app.AlertDialog
import android.text.InputType
import java.util.Calendar
import android.widget.ScrollView
import android.view.ViewGroup
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SavedScreen(private val context: Context, private val nav: AppNavigator) {
    private var selected = 0
    private lateinit var content: LinearLayout
    private lateinit var savedTab: TextView
    private lateinit var applicationsTab: TextView

    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(UiKit.dp(context,16),UiKit.dp(context,14),UiKit.dp(context,16),UiKit.dp(context,20)) }
        page.addView(UiKit.text(context,"সংরক্ষিত",22f,AppColors.ink,true))
        UiKit.addGap(page,10)
        val tabs=UiKit.horizontal(context).apply {
            setPadding(UiKit.dp(context,2),UiKit.dp(context,2),UiKit.dp(context,2),UiKit.dp(context,2))
            background=UiKit.rounded(0xFFF0EEF7.toInt(),14,0xFFF0EEF7.toInt())
        }
        savedTab = UiKit.text(context,"সংরক্ষিত চাকরি",13f,AppColors.green,true)
        applicationsTab = UiKit.text(context,"আমার আবেদন",13f,AppColors.muted,false)
        savedTab.setOnClickListener { selectTab(0) }
        applicationsTab.setOnClickListener { selectTab(1) }
        tabs.addView(savedTab,LinearLayout.LayoutParams(0,UiKit.dp(context,46),1f))
        tabs.addView(applicationsTab,LinearLayout.LayoutParams(0,UiKit.dp(context,46),1f))
        updateTabStyles()
        page.addView(tabs)
        UiKit.addGap(page,12)
        content=UiKit.vertical(context)
        page.addView(content)
        renderContent()
        return UiKit.scroll(context,page)
    }

    private fun selectTab(index:Int) {
        if (selected == index) return
        selected = index
        updateTabStyles()
        renderContent()
    }

    private fun updateTabStyles() {
        if (!::savedTab.isInitialized || !::applicationsTab.isInitialized) return
        listOf(savedTab, applicationsTab).forEachIndexed { index, tab ->
            val active = index == selected
            tab.gravity = Gravity.CENTER
            tab.setTextColor(if (active) AppColors.green else AppColors.muted)
            tab.setTypeface(null, if (active) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
            tab.background = UiKit.rounded(
                if (active) AppColors.white else Color.TRANSPARENT,
                11,
                if (active) AppColors.border else Color.TRANSPARENT
            )
            tab.isClickable = true
            tab.isFocusable = true
        }
    }

    private fun renderContent(){
        if(!::content.isInitialized)return
        content.removeAllViews()
        if(selected==0){
            val jobs=SavedJobStore.saved(context)
            if(jobs.isEmpty()){emptyState("♡","এখনো কোনো চাকরি সংরক্ষণ করেননি","চাকরির তালিকা থেকে সার্কুলারের পাশে থাকা ♡ চাপলে এখানে পাবেন।","চাকরি খুঁজুন"){nav.openTab(AppTab.JOBS)}}
            else jobs.forEach{job->
                val card=UiKit.vertical(context,AppColors.white).apply{
                    setPadding(UiKit.dp(context,13),UiKit.dp(context,12),UiKit.dp(context,13),UiKit.dp(context,12))
                    background=UiKit.rounded(AppColors.white,16,AppColors.border)
                    elevation=UiKit.dp(context,1).toFloat()
                }
                card.addView(UiKit.text(context,job.title,15f,AppColors.ink,true))
                UiKit.addGap(card,3)
                card.addView(UiKit.text(context,job.organization,11f,AppColors.muted))
                UiKit.addGap(card,4)
                card.addView(UiKit.text(context,"শেষ তারিখ: "+(job.deadline?.let{SimpleDateFormat("dd-MM-yyyy",Locale.getDefault()).format(Date(it))}?: "যাচাই হয়নি"),10f,AppColors.muted))
                UiKit.addGap(card,9)
                val actions=UiKit.horizontal(context).apply{gravity=Gravity.CENTER_VERTICAL}
                actions.addView(UiKit.text(context,"♥ সংরক্ষিত",11f,AppColors.green,true),LinearLayout.LayoutParams(0,-2,1f))
                actions.addView(UiKit.text(context,"বাতিল",11f,AppColors.orange,true).apply{
                    setPadding(UiKit.dp(context,10),UiKit.dp(context,7),UiKit.dp(context,10),UiKit.dp(context,7))
                    setOnClickListener{SavedJobStore.removeSaved(context,job.id);renderContent()}
                })
                actions.addView(UiKit.text(context,"Details & Apply  ↗",11f,AppColors.white,true).apply{
                    gravity=Gravity.CENTER
                    setPadding(UiKit.dp(context,10),UiKit.dp(context,8),UiKit.dp(context,10),UiKit.dp(context,8))
                    background=UiKit.rounded(AppColors.green,10,AppColors.green)
                    setOnClickListener{openUrl(job.applyUrl.ifBlank{job.url})}
                })
                card.addView(actions)
                content.addView(card);UiKit.addGap(content,9)
            }
        }else{
            val apps=SavedJobStore.applications(context)
            val heading=UiKit.horizontal(context).apply{gravity=Gravity.CENTER_VERTICAL}
            heading.addView(UiKit.text(context,"আমার আবেদনের তালিকা",15f,AppColors.ink,true),LinearLayout.LayoutParams(0,-2,1f))
            heading.addView(UiKit.text(context,"${apps.size} আবেদন",11f,AppColors.green,true))
            content.addView(heading);UiKit.addGap(content,11)
            val add=UiKit.text(context,"＋  আবেদন যোগ করুন",13f,AppColors.white,true).apply{
                gravity=Gravity.CENTER
                setPadding(UiKit.dp(context,12),UiKit.dp(context,12),UiKit.dp(context,12),UiKit.dp(context,12))
                background=UiKit.rounded(AppColors.green,13,AppColors.green)
                setOnClickListener{showAddApplicationDialog()}
            }
            content.addView(add);UiKit.addGap(content,10)
            if(apps.isEmpty()){
                val card=UiKit.vertical(context,AppColors.white).apply{
                    gravity=Gravity.CENTER
                    setPadding(UiKit.dp(context,18),UiKit.dp(context,22),UiKit.dp(context,18),UiKit.dp(context,22))
                    background=UiKit.rounded(AppColors.white,16,AppColors.border)
                }
                card.addView(UiKit.text(context,"▣",30f,AppColors.muted,true).apply{gravity=Gravity.CENTER})
                UiKit.addGap(card,8)
                card.addView(UiKit.text(context,"এখনো কোনো আবেদন যোগ করা হয়নি",15f,AppColors.ink,true).apply{gravity=Gravity.CENTER})
                card.addView(UiKit.text(context,"চাকরিতে আবেদন করার পর এখানে আবেদনের তথ্য সংরক্ষণ করতে পারবেন।",11f,AppColors.muted).apply{
                    gravity=Gravity.CENTER
                    setPadding(0,UiKit.dp(context,7),0,0)
                })
                content.addView(card)
            }else{
                apps.forEach{app->
                    val card=UiKit.vertical(context,AppColors.white).apply{
                        setPadding(UiKit.dp(context,13),UiKit.dp(context,12),UiKit.dp(context,13),UiKit.dp(context,12))
                        background=UiKit.rounded(AppColors.white,16,AppColors.border)
                        elevation=UiKit.dp(context,1).toFloat()
                    }
                    card.addView(UiKit.text(context,app.title,14f,AppColors.ink,true))
                    if(app.organization.isNotBlank())card.addView(UiKit.text(context,app.organization,11f,AppColors.muted))
                    if(app.position.isNotBlank())card.addView(UiKit.text(context,"পদ: "+app.position,11f,AppColors.ink))
                    UiKit.addGap(card,5)
                    card.addView(UiKit.text(context,"আবেদনের তারিখ: "+SimpleDateFormat("dd-MM-yyyy",Locale.getDefault()).format(Date(app.appliedDate)),10f,AppColors.muted))
                    card.addView(UiKit.text(context,"অবস্থা: "+app.status,11f,AppColors.green,true))
                    if(app.applicationId.isNotBlank())card.addView(UiKit.text(context,"Application ID: "+app.applicationId,10f,AppColors.muted))
                    if(app.encryptedCloudCredentials.isNotBlank()) {
                        card.addView(UiKit.text(context,"🔐  Teletalk ID ও Password দেখুন",11f,AppColors.green,true).apply {
                            setPadding(0,UiKit.dp(context,9),0,UiKit.dp(context,5))
                            setOnClickListener {
                                val passphrase = EditText(context).apply {
                                    hint = "Recovery Passphrase লিখুন"
                                    inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                                }
                                val unlock = AlertDialog.Builder(context)
                                    .setTitle("Teletalk তথ্য আনলক")
                                    .setMessage("যে Recovery Passphrase দিয়ে তথ্য এনক্রিপ্ট করেছিলেন সেটি লিখুন।")
                                    .setView(passphrase)
                                    .setNegativeButton("বাতিল",null)
                                    .setPositiveButton("দেখুন",null)
                                    .create()
                                unlock.setOnShowListener {
                                    unlock.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                                        try {
                                            val credentials = TeletalkCloudSync.decryptCredentials(
                                                app.encryptedCloudCredentials, passphrase.text.toString()
                                            )
                                            AlertDialog.Builder(context)
                                                .setTitle("Teletalk Login তথ্য")
                                                .setMessage("User ID: ${credentials.first}\nPassword: ${credentials.second}")
                                                .setPositiveButton("বন্ধ",null)
                                                .show()
                                            unlock.dismiss()
                                        } catch (_: Exception) {
                                            passphrase.error = "Recovery Passphrase সঠিক নয়"
                                        }
                                    }
                                }
                                unlock.show()
                            }
                        })
                    }
                    val actions=UiKit.horizontal(context).apply{gravity=Gravity.CENTER_VERTICAL}
                    actions.addView(UiKit.text(context,"সম্পাদনা",11f,AppColors.green,true).apply{
                        setPadding(0,UiKit.dp(context,9),UiKit.dp(context,18),0)
                        setOnClickListener{showAddApplicationDialog(app)}
                    },LinearLayout.LayoutParams(0,-2,1f))
                    actions.addView(UiKit.text(context,"মুছে ফেলুন",10f,AppColors.orange,true).apply{
                        setPadding(0,UiKit.dp(context,9),0,0)
                        setOnClickListener{
                            AlertDialog.Builder(context).setMessage("এই আবেদনের তথ্য মুছে ফেলবেন?")
                                .setNegativeButton("না",null)
                                .setPositiveButton("হ্যাঁ"){_,_->SavedJobStore.removeApplication(context,app.id);renderContent()}
                                .show()
                        }
                    })
                    card.addView(actions)
                    content.addView(card);UiKit.addGap(content,9)
                }
            }
        }
    }

    private fun emptyState(icon:String,title:String,description:String,action:String,onAction:()->Unit){
        val card=UiKit.vertical(context,AppColors.white).apply{
            gravity=Gravity.CENTER
            setPadding(UiKit.dp(context,16),UiKit.dp(context,20),UiKit.dp(context,16),UiKit.dp(context,20))
            background=UiKit.rounded(AppColors.white,16,AppColors.border)
        }
        card.addView(UiKit.text(context,icon,30f,AppColors.green,true).apply{gravity=Gravity.CENTER})
        UiKit.addGap(card,7)
        card.addView(UiKit.text(context,title,15f,AppColors.ink,true).apply{gravity=Gravity.CENTER})
        card.addView(UiKit.text(context,description,11f,AppColors.muted).apply{gravity=Gravity.CENTER;setPadding(0,UiKit.dp(context,6),0,UiKit.dp(context,12))})
        card.addView(UiKit.text(context,action+"  →",12f,AppColors.green,true).apply{
            gravity=Gravity.CENTER
            setPadding(UiKit.dp(context,14),UiKit.dp(context,9),UiKit.dp(context,14),UiKit.dp(context,9))
            background=UiKit.rounded(AppColors.primaryLight,12,AppColors.primaryLight)
            setOnClickListener{onAction()}
        })
        content.addView(card)
    }

    private fun showAddApplicationDialog(existing:ApplicationRecord?=null){
        val scroll=android.widget.ScrollView(context).apply{isFillViewport=false}
        val box=UiKit.vertical(context).apply{
            setPadding(UiKit.dp(context,16),UiKit.dp(context,6),UiKit.dp(context,16),UiKit.dp(context,14))
        }
        scroll.addView(box)
        fun label(value:String){
            box.addView(UiKit.text(context,value,12f,AppColors.ink,true).apply{
                setPadding(0,UiKit.dp(context,8),0,UiKit.dp(context,4))
            })
        }
        fun field(hint:String,value:String="",type:Int=InputType.TYPE_CLASS_TEXT):EditText{
            return EditText(context).apply{
                this.hint=hint
                setText(value)
                textSize=14f
                inputType=type
                setSingleLine(true)
                setPadding(UiKit.dp(context,12),UiKit.dp(context,10),UiKit.dp(context,12),UiKit.dp(context,10))
                background=UiKit.rounded(AppColors.white,10,AppColors.border)
            }.also{box.addView(it,LinearLayout.LayoutParams(-1,UiKit.dp(context,48)))}
        }
        label("চাকরির তথ্য")
        val organization=field("প্রতিষ্ঠানের নাম *",existing?.organization.orEmpty())
        val title=field("নিয়োগ বিজ্ঞপ্তি / চাকরির নাম *",existing?.title.orEmpty())
        val position=field("পদের নাম *",existing?.position.orEmpty())
        label("আবেদনের অ্যাকাউন্ট তথ্য")
        val userId=field("Teletalk User ID",existing?.userId.orEmpty())
        val password=field("Password (ফাঁকা রাখলে আগেরটি থাকবে)","",InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        val applicationId=field("Application ID",existing?.applicationId.orEmpty())
        label("আবেদনের অবস্থা")
        val statuses=listOf("আবেদন সম্পন্ন","প্রক্রিয়াধীন","ফি জমা বাকি","অনুমোদিত","বাতিল")
        val spinner=Spinner(context).apply{
            adapter=ArrayAdapter(context,android.R.layout.simple_spinner_dropdown_item,statuses)
            setSelection(statuses.indexOf(existing?.status).takeIf{it>=0}?:0)
        }
        box.addView(spinner,LinearLayout.LayoutParams(-1,UiKit.dp(context,48)))
        val calendar=Calendar.getInstance().apply{timeInMillis=existing?.appliedDate?:System.currentTimeMillis()}
        val dateButton=UiKit.text(context,"তারিখ: "+SimpleDateFormat("dd-MM-yyyy",Locale.getDefault()).format(calendar.time),13f,AppColors.green,true).apply{
            setPadding(UiKit.dp(context,12),UiKit.dp(context,12),UiKit.dp(context,12),UiKit.dp(context,12))
            background=UiKit.rounded(AppColors.primaryLight,10,AppColors.border)
            setOnClickListener{
                DatePickerDialog(context,{_,year,month,day->
                    calendar.set(year,month,day,12,0,0);calendar.set(Calendar.MILLISECOND,0)
                    text="তারিখ: "+SimpleDateFormat("dd-MM-yyyy",Locale.getDefault()).format(calendar.time)
                },calendar.get(Calendar.YEAR),calendar.get(Calendar.MONTH),calendar.get(Calendar.DAY_OF_MONTH)).show()
            }
        }
        UiKit.addGap(box,8);box.addView(dateButton,LinearLayout.LayoutParams(-1,-2))
        label("মোবাইল নম্বর")
        val mobile=field("মোবাইল নম্বর",existing?.mobile.orEmpty(),InputType.TYPE_CLASS_PHONE)
        UiKit.addGap(box,8)
        box.addView(UiKit.text(context,"🔒 Teletalk User ID ও Password Cloud Backup/Sync-এ যাবে; Password সুরক্ষিতভাবে এনক্রিপ্ট করা হবে। Job Mate Login Password Drive Backup-এ যাবে না।",10.5f,AppColors.muted))
        val dialog=AlertDialog.Builder(context)
            .setTitle(if(existing==null)"আবেদনের তথ্য যোগ করুন" else "আবেদনের তথ্য সম্পাদনা")
            .setView(scroll)
            .setNegativeButton("বাতিল",null)
            .setPositiveButton("সংরক্ষণ",null)
            .create()
        dialog.setOnShowListener{
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener{
                var valid=true
                if(organization.text.isNullOrBlank()){organization.error="প্রতিষ্ঠানের নাম লিখুন";valid=false}
                if(title.text.isNullOrBlank()){title.error="নিয়োগ বিজ্ঞপ্তির নাম লিখুন";valid=false}
                if(position.text.isNullOrBlank()){position.error="পদের নাম লিখুন";valid=false}
                if(!valid)return@setOnClickListener
                val applied=calendar.timeInMillis
                fun persistApplication(recoveryPassphrase:String) {
                    try {
                        if(existing==null){
                            SavedJobStore.addApplication(
                                context,title.text.toString(),organization.text.toString(),spinner.selectedItem.toString(),
                                position.text.toString(),userId.text.toString(),password.text.toString(),
                                applicationId.text.toString(),mobile.text.toString(),applied,recoveryPassphrase
                            )
                        }else{
                            SavedJobStore.updateApplication(
                                context,existing.id,title.text.toString(),organization.text.toString(),spinner.selectedItem.toString(),
                                position.text.toString(),userId.text.toString(),password.text.toString(),
                                applicationId.text.toString(),mobile.text.toString(),applied,recoveryPassphrase
                            )
                        }
                        renderContent()
                        dialog.dismiss()
                    } catch (_: Exception) {
                        password.error = "তথ্য নিরাপদে এনক্রিপ্ট করা যায়নি। আবার চেষ্টা করুন।"
                        Toast.makeText(context,"Teletalk তথ্য এনক্রিপশন ব্যর্থ হয়েছে; সংরক্ষণ হয়নি।",Toast.LENGTH_LONG).show()
                    }
                }
                if (userId.text.isNotBlank() || password.text.isNotBlank()) {
                    val phrase = EditText(context).apply {
                        hint = "Recovery Passphrase (কমপক্ষে ১২ অক্ষর)"
                        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                    }
                    val confirm = EditText(context).apply {
                        hint = "আবার Recovery Passphrase লিখুন"
                        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                    }
                    val phraseBox = UiKit.vertical(context).apply {
                        setPadding(UiKit.dp(context,18),UiKit.dp(context,8),UiKit.dp(context,18),UiKit.dp(context,8))
                        addView(phrase,LinearLayout.LayoutParams(-1,UiKit.dp(context,52)))
                        addView(confirm,LinearLayout.LayoutParams(-1,UiKit.dp(context,52)))
                    }
                    AlertDialog.Builder(context)
                        .setTitle("Teletalk Recovery Passphrase")
                        .setMessage("এই Passphrase মনে রাখুন। অন্য ফোনে Teletalk ID ও Password খুলতে এটি লাগবে। এটি Job Mate বা Firebase-এ সংরক্ষণ করা হবে না।")
                        .setView(phraseBox)
                        .setNegativeButton("বাতিল",null)
                        .setPositiveButton("নিরাপদে সংরক্ষণ",null)
                        .create().also { phraseDialog ->
                            phraseDialog.setOnShowListener {
                                phraseDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                                    val first = phrase.text.toString()
                                    if (first.length < 12) phrase.error = "কমপক্ষে ১২ অক্ষর দিন"
                                    else if (first != confirm.text.toString()) confirm.error = "Passphrase মিলছে না"
                                    else {
                                        persistApplication(first)
                                        phraseDialog.dismiss()
                                    }
                                }
                            }
                            phraseDialog.show()
                        }
                } else persistApplication("")
            }
        }
        dialog.show()
    }

    private fun openUrl(url:String){
        try{context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}
        catch(_:Exception){Toast.makeText(context,"লিংক খোলা যাচ্ছে না",Toast.LENGTH_SHORT).show()}
    }
}
