package com.justnaiz.project_trmp_1.articles

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.justnaiz.project_trmp_1.R

class ArticlesFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_articles, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        val recyclerView = view?.findViewById<RecyclerView>(R.id.recyclerViewArticles)
        val articles = listOf(
            ArticleItem(
                getString(R.string.article_breakfast_title),
                getString(R.string.article_breakfast_desc),
            ),
            ArticleItem(
                getString(R.string.article_workout_title),
                getString(R.string.article_workout_desc),
            ),
            ArticleItem(
                getString(R.string.article_recipe_title),
                getString(R.string.article_recipe_desc),
            )
        )

        val adapter = ArticlesAdapter(articles) { article ->
            val bundle = Bundle().apply {
                putString("article_title", article.title)
                putString("article_content", getArticleContent(article.title))
            }
            findNavController().navigate(R.id.navigation_article_detail, bundle)
        }

        recyclerView?.layoutManager = LinearLayoutManager(requireContext())
        recyclerView?.adapter = adapter
    }

    private fun getArticleContent(title: String): String {
        return when (title) {
            getString(R.string.article_breakfast_title) -> getString(R.string.article_breakfast_content)
            getString(R.string.article_workout_title) -> getString(R.string.article_workout_content)
            getString(R.string.article_recipe_title) -> getString(R.string.article_recipe_content)
            else -> getString(R.string.article_content)
        }
    }
}

data class ArticleItem(
    val title: String,
    val description: String,
)

class ArticlesAdapter(
    private val articles: List<ArticleItem>,
    private val onItemClick: (ArticleItem) -> Unit
) : RecyclerView.Adapter<ArticlesAdapter.ArticleViewHolder>() {

    class ArticleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tvArticleTitle)
        val description: TextView = itemView.findViewById(R.id.tvArticleDescription)
        val readMoreButton: Button = itemView.findViewById(R.id.btnReadMore)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArticleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_article, parent, false)
        return ArticleViewHolder(view)
    }

    override fun onBindViewHolder(holder: ArticleViewHolder, position: Int) {
        val article = articles[position]
        holder.title.text = article.title
        holder.description.text = article.description

        holder.readMoreButton.setOnClickListener {
            onItemClick(article)
        }
    }

    override fun getItemCount() = articles.size
}