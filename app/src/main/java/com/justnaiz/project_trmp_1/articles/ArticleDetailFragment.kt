package com.justnaiz.project_trmp_1.articles

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import android.widget.Button
import androidx.navigation.fragment.findNavController
import com.justnaiz.project_trmp_1.R

class ArticleDetailFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_article_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvArticleTitle = view.findViewById<TextView>(R.id.tvArticleTitle)
        val tvArticleContent = view.findViewById<TextView>(R.id.tvArticleContent)
        val btnBack = view.findViewById<Button>(R.id.btnBack)

        val articleTitle = arguments?.getString("article_title") ?: "Статья"
        val articleContent = arguments?.getString("article_content") ?: "Содержание статьи"

        tvArticleTitle.text = articleTitle
        tvArticleContent.text = articleContent

        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}