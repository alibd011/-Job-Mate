package com.alibd.jobmate

import android.app.AlertDialog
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

    fun create(): View {
        val page = UiKit.page(context).apply { setPadding(UiKit.dp(context,16),UiKit.dp(context,14),UiKit.dp(context,16),UiKit.dp(context,20)) }
        page.addView(UiKit.sectionTitle(context,"সংরক্ষিত","আপনার পছন্দের চাকরি ও আবেদনের তথ্য"))
        UiKit.addGap(page,10)
        val tabs=UiKit.horizontal(context).apply {
            setPadding(UiKit.dp(context,2),UiKit.dp(context,2),UiKit.dp(context,2),UiKit.dp(context,2))
            background=UiKit.rounded(0xFFF0EEF7.toInt(),14,0xFFF0EEF7.toInt())
        }
        tabs.addView(tab("সংরক্ষিত চাকরি",0),LinearLayout.LayoutParams(0,UiKit.dp(context,42),1f))
        tabs.addView(tab("আমার আবেদন",1),LinearLayout.LayoutParams(0,UiKit.dp(context,42),1f))
        page.addView(tabs)
        UiKit.addGap(page,12)
        content=UiKit.vertical(context)
        page.addView(content)
        renderContent()
        return UiKit.scroll(context,page)
    }

    private fun tab(label:String,index:Int):TextView=UiKit.text(context,label,13f,
        if(selected==index) AppColors.green else AppColors.muted,selected==index).apply {
        gravity=Gravity.CENTER
        background=UiKit.rounded(if(selected==index) AppColors.white else Color.TRANSPARENT,11,
            if(selected==index) AppColors.border else Color.TRANSPARENT)
        setOnClickListener {
            selected=index
            val row=parent as? LinearLayout
            row?.let { for(i in 0 until it.childCount){
                val child=it.getChildAt(i) as TextView
                val active=i==selected
                child.setTextColor(if(active) AppColors.green else AppColors.muted)
                child.background=UiKit.rounded(if(active) AppColors.white else Color.TRANSPARENT,11,if(active) AppColors.border else Color.TRANSPARENT)
            }}
            renderContent()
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
            val add=UiKit.text(context,"＋  আবেদন যোগ করুন",14f,AppColors.white,true).apply{
                gravity=Gravity.CENTER
                setPadding(UiKit.dp(context,12),UiKit.dp(context,13),UiKit.dp(context,12),UiKit.dp(context,13))
                background=UiKit.rounded(AppColors.green,13,AppColors.green)
                setOnClickListener{showAddApplicationDialog()}
            }
            content.addView(add);UiKit.addGap(content,11)
            if(apps.isEmpty()) emptyState("▣","এখনো কোনো আবেদন যোগ করা হয়নি","যে চাকরিতে আবেদন করেছেন, তার পদ ও প্রতিষ্ঠানের নাম যোগ করুন।","আবেদন যোগ করুন"){showAddApplicationDialog()}
            else apps.forEach{app->
                val card=UiKit.vertical(context,AppColors.white).apply{
                    setPadding(UiKit.dp(context,13),UiKit.dp(context,12),UiKit.dp(context,13),UiKit.dp(context,12))
                    background=UiKit.rounded(AppColors.white,16,AppColors.border)
                }
                card.addView(UiKit.text(context,app.title,14f,AppColors.ink,true))
                if(app.organization.isNotBlank())card.addView(UiKit.text(context,app.organization,11f,AppColors.muted))
                UiKit.addGap(card,5)
                card.addView(UiKit.text(context,"আবেদনের তারিখ: "+SimpleDateFormat("dd-MM-yyyy",Locale.getDefault()).format(Date(app.appliedDate)),10f,AppColors.muted))
                card.addView(UiKit.text(context,"অবস্থা: "+app.status,11f,AppColors.green,true))
                card.addView(UiKit.text(context,"মুছে ফেলুন",10f,AppColors.orange,true).apply{
                    gravity=Gravity.END
                    setPadding(0,UiKit.dp(context,8),0,0)
                    setOnClickListener{SavedJobStore.removeApplication(context,app.id);renderContent()}
                })
                content.addView(card);UiKit.addGap(content,9)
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

    private fun showAddApplicationDialog(){
        val box=UiKit.vertical(context)
        val title=EditText(context).apply{hint="পদের নাম *";setSingleLine(true)}
        val organization=EditText(context).apply{hint="প্রতিষ্ঠানের নাম";setSingleLine(true)}
        box.addView(title);box.addView(organization)
        AlertDialog.Builder(context).setTitle("আবেদনের তথ্য যোগ করুন").setView(box)
            .setNegativeButton("বাতিল",null)
            .setPositiveButton("সংরক্ষণ"){_,_->
                if(title.text.toString().isBlank())Toast.makeText(context,"পদের নাম লিখুন",Toast.LENGTH_SHORT).show()
                else{SavedJobStore.addApplication(context,title.text.toString(),organization.text.toString());renderContent()}
            }.show()
    }

    private fun openUrl(url:String){
        try{context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))}
        catch(_:Exception){Toast.makeText(context,"লিংক খোলা যাচ্ছে না",Toast.LENGTH_SHORT).show()}
    }
}
