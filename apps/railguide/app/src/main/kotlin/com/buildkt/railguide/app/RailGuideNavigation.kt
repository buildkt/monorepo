package com.buildkt.railguide.app

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.railguide.domain.repository.ArticleRepository
import com.buildkt.railguide.feature.articledetail.ArticleDetailReducer
import com.buildkt.railguide.feature.articledetail.ArticleDetailUiState
import com.buildkt.railguide.feature.articledetail.articleDetailPane
import com.buildkt.railguide.feature.articledetail.loadArticleDetail
import com.buildkt.railguide.feature.articledetail.refreshArticleDetail
import com.buildkt.railguide.feature.articlelist.ArticleListReducer
import com.buildkt.railguide.feature.articlelist.articleListPane
import com.buildkt.railguide.feature.articlelist.loadArticles
import com.buildkt.railguide.feature.articlelist.refreshArticles
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.railguide.feature.articlelist.ArticleListIntent

object RailGuideRoutes {
    const val GRAPH = "railguide"
    const val ARTICLE_LIST = "railguide/articles"
    const val ARTICLE_DETAIL = "railguide/articles/{articleId}"

    fun articleDetail(articleId: String) = "railguide/articles/$articleId"
}

fun NavGraphBuilder.railGuideNavigation(
    navController: NavController,
    repository: ArticleRepository,
) = navigation(
    route = RailGuideRoutes.GRAPH,
    startDestination = RailGuideRoutes.ARTICLE_LIST,
) {
    articleListPane(navController, route = RailGuideRoutes.ARTICLE_LIST) {
        reducer = ArticleListReducer

        sideEffects {
            paneLaunched = loadArticles(repository)
            refreshRequested = refreshArticles(repository)
            retryClicked = loadArticles(repository)
            articleClicked = navigateToRoute { _, intent ->
                intent as ArticleListIntent.ArticleClicked
                RailGuideRoutes.articleDetail(intent.articleId)
            }
        }
    }

    articleDetailPane(
        navController = navController,
        route = RailGuideRoutes.ARTICLE_DETAIL,
        initialState = ArticleDetailUiState.Loading,
    ) {
        reducer = ArticleDetailReducer

        sideEffects {
            paneLaunched = loadArticleDetail(repository)
            backClicked = navigateToEvent(NavigationEvent.PopBack)
            refreshRequested = refreshArticleDetail(repository)
            retryClicked = loadArticleDetail(repository)
        }
    }
}
