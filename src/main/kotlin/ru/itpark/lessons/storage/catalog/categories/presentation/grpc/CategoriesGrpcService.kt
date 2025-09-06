package ru.itpark.lessons.storage.catalog.categories.presentation.grpc

import io.grpc.Status
import io.grpc.StatusRuntimeException
import io.grpc.stub.StreamObserver
import net.devh.boot.grpc.server.service.GrpcService
import ru.itpark.lessons.storage.generated.proto.categories.Categories
import ru.itpark.lessons.storage.generated.proto.categories.CategoryServiceGrpc
import ru.itpark.lessons.storage.generated.proto.categories.GetCategoriesRequest
import ru.itpark.lessons.storage.generated.proto.categories.GetCategoriesResponse
import java.util.*
import ru.itpark.lessons.storage.generated.jooq.catalog.categories.tables.pojos.Categories as CategoriesPojo

@GrpcService
class CategoriesGrpcService : CategoryServiceGrpc.CategoryServiceImplBase() {
    override fun getCategories(
        request: GetCategoriesRequest,
        responseObserver: StreamObserver<GetCategoriesResponse>,
    ) {
        request.validate()?.let {
            responseObserver.onError(it)
            return
        }

        val categoriesList =
            listOf(
                CategoriesPojo(
                    id = UUID.randomUUID(),
                    title = "pupupu",
                    description = "pupupu",
                    imageUrl = UUID.randomUUID().toString(),
                ),
                CategoriesPojo(
                    id = UUID.randomUUID(),
                    title = "pupupu",
                    description = "pupupu",
                    imageUrl = UUID.randomUUID().toString(),
                ),
                CategoriesPojo(
                    id = UUID.randomUUID(),
                    title = "pupupu",
                    description = "pupupu",
                    imageUrl = UUID.randomUUID().toString(),
                ),
                CategoriesPojo(
                    id = UUID.randomUUID(),
                    title = "pupupu",
                    description = "pupupu",
                    imageUrl = "",
                ),
                CategoriesPojo(
                    id = UUID.randomUUID(),
                    title = "pupupu",
                    description = "pupupu",
                    imageUrl = "",
                ),
            )

        val categoryResponse =
            GetCategoriesResponse
                .newBuilder()
                .addAllCategories(
                    categoriesList.map { ktCategory ->
                        val categoriesBuilder =
                            Categories
                                .newBuilder()
                                .setCategoryId(ktCategory.id.toString())
                                .setTitle(ktCategory.title)
                                .setDescription(ktCategory.description)

                        if (ktCategory.imageUrl != "") categoriesBuilder.setImageUrl(ktCategory.imageUrl)

                        categoriesBuilder.build()
                    },
                ).build()

        responseObserver.onNext(categoryResponse)
        responseObserver.onCompleted()
    }

    fun GetCategoriesRequest.validate(): StatusRuntimeException? {
        if (!hasCategoryId()) {
            return Status.INVALID_ARGUMENT
                .withDescription("Поле categoryId обязательно")
                .asRuntimeException()
        }

        return null
    }
}
